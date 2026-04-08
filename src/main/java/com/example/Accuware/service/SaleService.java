package com.example.Accuware.service;

import com.example.Accuware.dto.SaleLineRequestDTO;
import com.example.Accuware.dto.SaleLineResponseDTO;
import com.example.Accuware.dto.SaleRequestDTO;
import com.example.Accuware.dto.SaleResponseDTO;
import com.example.Accuware.entity.*;
import com.example.Accuware.repository.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.example.Accuware.exception.BusinessException;
import com.example.Accuware.exception.InsufficientStockException;
import com.example.Accuware.exception.ResourceNotFoundException;
import com.example.Accuware.security.SecurityUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// service/SaleService.java
@Service
@RequiredArgsConstructor
@Transactional
public class SaleService {

    private final SaleRepository saleRepository;
    private final SaleLineRepository saleLineRepository;
    private final SaleInvoiceRepository saleInvoiceRepository;
    private final CustomerRepository customerRepository;
    private final FirmRepository firmRepository;
    private final StaffRepository staffRepository;
    private final BatchRepository batchRepository;
    private final InventoryRepository inventoryRepository;
    private final StockMovementRepository stockMovementRepository;
    private final PaymentService paymentService;
    private final StaffService staffService;
    private final SecurityUtils securityUtils;
    private final InvoiceNumberService invoiceNumberService;

    public SaleResponseDTO addSale(SaleRequestDTO dto, Integer firmId) {
        // verify logged-in staff belongs to firm
        Staff staff = staffService.verifyAndGetCurrentStaff(firmId);
        // note: dto doesn't strictly need setStaffId here if entity binds correctly, but we'll adapt.
        
        Customer customer = customerRepository.findById(dto.getCustId())
            .orElseThrow(() -> new ResourceNotFoundException(
                "Customer not found: " + dto.getCustId()));
        Firm firm = firmRepository.findById(dto.getFirmId())
            .orElseThrow(() -> new ResourceNotFoundException(
                "Firm not found: " + dto.getFirmId()));

        // validate stock for all lines before any writes
        for (SaleLineRequestDTO lineDto : dto.getLines()) {
            Inventory inventory = inventoryRepository
                .findByBatchIdAndFirmIdForUpdate(lineDto.getBatchId(), dto.getFirmId())
                .orElseThrow(() -> new ResourceNotFoundException(
                    "No inventory found for batch: " + lineDto.getBatchId()));
            if (inventory.getQtyAvailable() < lineDto.getQty()) {
                throw new InsufficientStockException(
                    "Insufficient stock for batch " + lineDto.getBatchId() +
                    ". Available: " + inventory.getQtyAvailable() +
                    ", Requested: " + lineDto.getQty());
            }
        }

        Payment payment = null;
        if (dto.getPayment() != null) {
            payment = paymentService.createPayment(dto.getPayment());
        }

        Sale sale = new Sale();
        sale.setCustomer(customer);
        sale.setFirm(firm);
        sale.setStaff(staff);
        sale.setPayment(payment);
        sale.setStatus("active");
        sale.setSaleDate(dto.getSaleDate() != null ? dto.getSaleDate() : LocalDate.now());
        Sale savedSale = saleRepository.save(sale);

        List<SaleLineResponseDTO> lineResponses = new ArrayList<>();
        for (SaleLineRequestDTO lineDto : dto.getLines()) {
            Batch batch = batchRepository.findById(lineDto.getBatchId())
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Batch not found: " + lineDto.getBatchId()));

            SaleLine line = new SaleLine();
            line.setSale(savedSale);
            line.setBatch(batch);
            line.setQty(lineDto.getQty());
            line.setUnitPrice(lineDto.getUnitPrice());
            saleLineRepository.save(line);

            Inventory inventory = inventoryRepository
                .findByBatchIdAndFirmIdForUpdate(batch.getBatchId(), firm.getFirmId())
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Inventory not found"));
            inventory.setQtyAvailable(inventory.getQtyAvailable() - lineDto.getQty());
            inventory.setLastUpdated(LocalDateTime.now());
            inventoryRepository.save(inventory);

            StockMovement movement = new StockMovement();
            movement.setInventory(inventory);
            movement.setStaff(staff);
            movement.setMovementDate(LocalDateTime.now());
            movement.setQty(-lineDto.getQty());
            movement.setMovementType("sale");
            movement.setReferenceId(savedSale.getSaleId());
            movement.setReferenceType("sale");
            movement.setNote("Sale recorded");
            stockMovementRepository.save(movement);

            lineResponses.add(new SaleLineResponseDTO(
                line.getLineId(), batch.getBatchId(),
                batch.getProduct().getName(),
                batch.getProduct().getBrand(),
                line.getQty(), line.getUnitPrice()
            ));
        }

        SaleInvoice invoice = new SaleInvoice();
        invoice.setSale(savedSale);
        invoice.setPayment(payment);
        invoice.setFirm(firm);
        invoice.setStaff(staff);
        invoice.setInvoiceNumber(
            invoiceNumberService.generateSaleInvoiceNumber(firm.getFirmId()));
        SaleInvoice savedInvoice = saleInvoiceRepository.save(invoice);

        return buildResponse(savedSale, lineResponses, payment, savedInvoice);
    }

    public SaleResponseDTO getById(Integer saleId, Integer firmId) {
        // verify access then scope the query to that firm
        staffService.verifyAndGetCurrentStaff(firmId);
        Sale sale = saleRepository.findByIdAndFirmId(saleId, firmId)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Sale not found or does not belong to your firm: " + saleId));
        return buildResponse(sale);
    }

    public Page<SaleResponseDTO> getByFirm(Integer firmId, Pageable pageable) {
        staffService.verifyAndGetCurrentStaff(firmId);
        return saleRepository.findActiveByFirmId(firmId, pageable)
            .map(this::buildResponse);
    }

    public Page<SaleResponseDTO> getByCustomer(Integer custId, Integer firmId,
            Pageable pageable) {
        staffService.verifyAndGetCurrentStaff(firmId);
        // customer lookup already scoped to firm via firmId param
        return saleRepository.findActiveByFirmId(firmId, pageable)
            .map(this::buildResponse);
    }

    public Page<SaleResponseDTO> getByDateRange(Integer firmId, LocalDate from,
            LocalDate to, Pageable pageable) {
        staffService.verifyAndGetCurrentStaff(firmId);
        return saleRepository.findActiveByFirmIdAndDateRange(firmId, from, to, pageable)
            .map(this::buildResponse);
    }

    public void cancelSale(Integer saleId, Integer firmId) {
        staffService.verifyAndGetCurrentStaff(firmId);
        Sale sale = saleRepository.findByIdAndFirmId(saleId, firmId)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Sale not found or does not belong to your firm: " + saleId));

        if ("cancelled".equals(sale.getStatus())) {
            throw new BusinessException("Sale is already cancelled");
        }

        sale.setStatus("cancelled");
        saleRepository.save(sale);

        List<SaleLine> lines = saleLineRepository.findBySaleId(saleId);
        for (SaleLine line : lines) {
            Inventory inventory = inventoryRepository
                .findByBatchIdAndFirmIdForUpdate(
                    line.getBatch().getBatchId(), sale.getFirm().getFirmId())
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Inventory not found"));
            inventory.setQtyAvailable(inventory.getQtyAvailable() + line.getQty());
            inventory.setLastUpdated(LocalDateTime.now());
            inventoryRepository.save(inventory);

            StockMovement reversal = new StockMovement();
            reversal.setInventory(inventory);
            reversal.setStaff(sale.getStaff());
            reversal.setMovementDate(LocalDateTime.now());
            reversal.setQty(line.getQty());
            reversal.setMovementType("adjustment");
            reversal.setReferenceId(saleId);
            reversal.setReferenceType("sale");
            reversal.setNote("Sale cancelled — stock restored");
            stockMovementRepository.save(reversal);
        }

        if (sale.getPayment() != null) {
            paymentService.cancelPayment(sale.getPayment().getPaymentId(), firmId);
        }
    }

    private SaleResponseDTO buildResponse(Sale sale) {
        List<SaleLineResponseDTO> lines = saleLineRepository
            .findBySaleId(sale.getSaleId())
            .stream()
            .map(l -> new SaleLineResponseDTO(
                l.getLineId(), l.getBatch().getBatchId(),
                l.getBatch().getProduct().getName(),
                l.getBatch().getProduct().getBrand(),
                l.getQty(), l.getUnitPrice()
            )).toList();

        SaleInvoice invoice = saleInvoiceRepository
            .findBySaleId(sale.getSaleId()).orElse(null);

        return buildResponse(sale, lines, sale.getPayment(), invoice);
    }

    private SaleResponseDTO buildResponse(Sale sale,
            List<SaleLineResponseDTO> lines, Payment payment,
            SaleInvoice invoice) {
        return new SaleResponseDTO(
            sale.getSaleId(),
            sale.getCustomer().getCustId(),
            sale.getCustomer().getName(),
            sale.getFirm().getFirmId(),
            sale.getFirm().getName(),
            sale.getStaff().getStaffId(),
            sale.getStaff().getName(),
            sale.getSaleDate(),
            sale.getStatus(),
            lines,
            payment != null ? paymentService.toResponse(payment) : null,
            invoice != null ? Math.toIntExact(invoice.getInvoiceId()) : null,
            invoice != null ? invoice.getInvoiceNumber() : null
        );
    }
}
