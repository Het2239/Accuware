package com.example.Accuware.service;

import com.example.Accuware.dto.SaleLineRequestDTO;
import com.example.Accuware.dto.SaleLineResponseDTO;
import com.example.Accuware.dto.SaleRequestDTO;
import com.example.Accuware.dto.SaleResponseDTO;
import com.example.Accuware.entity.*;
import com.example.Accuware.repository.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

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

    public SaleResponseDTO addSale(SaleRequestDTO dto) {

        // 1. validate header entities
        Customer customer = customerRepository.findById(dto.getCustId())
                .orElseThrow(() -> new RuntimeException("Customer not found"));
        Firm firm = firmRepository.findById(dto.getFirmId())
                .orElseThrow(() -> new RuntimeException("Firm not found"));
        Staff staff = staffRepository.findById(dto.getStaffId())
                .orElseThrow(() -> new RuntimeException("Staff not found"));

        // 2. validate stock availability for all lines before saving anything
        for (SaleLineRequestDTO lineDto : dto.getLines()) {
            Inventory inventory = inventoryRepository
                    .findByBatchIdAndFirmId(lineDto.getBatchId(), dto.getFirmId())
                    .orElseThrow(() -> new RuntimeException(
                            "No inventory found for batch: " + lineDto.getBatchId()));
            if (inventory.getQtyAvailable() < lineDto.getQty()) {
                throw new RuntimeException(
                        "Insufficient stock for batch " + lineDto.getBatchId() +
                                ". Available: " + inventory.getQtyAvailable() +
                                ", Requested: " + lineDto.getQty());
            }
        }

        // 3. create payment if provided
        Payment payment = null;
        if (dto.getPayment() != null) {
            payment = paymentService.createPayment(dto.getPayment());
        }

        // 4. save sale header
        Sale sale = new Sale();
        sale.setCustomer(customer);
        sale.setFirm(firm);
        sale.setStaff(staff);
        sale.setPayment(payment);
        sale.setSaleDate(
                dto.getSaleDate() != null ? dto.getSaleDate() : LocalDate.now()
        );
        Sale savedSale = saleRepository.save(sale);

        // 5. process each line
        List<SaleLineResponseDTO> lineResponses = new ArrayList<>();
        for (SaleLineRequestDTO lineDto : dto.getLines()) {
            Batch batch = batchRepository.findById(lineDto.getBatchId())
                    .orElseThrow(() -> new RuntimeException(
                            "Batch not found: " + lineDto.getBatchId()));

            // save sale line
            SaleLine line = new SaleLine();
            line.setSale(savedSale);
            line.setBatch(batch);
            line.setQty(lineDto.getQty());
            line.setUnitPrice(lineDto.getUnitPrice());
            saleLineRepository.save(line);

            // deduct from inventory
            Inventory inventory = inventoryRepository
                    .findByBatchIdAndFirmId(batch.getBatchId(), firm.getFirmId())
                    .orElseThrow(() -> new RuntimeException("Inventory not found"));

            inventory.setQtyAvailable(inventory.getQtyAvailable() - lineDto.getQty());
            inventory.setLastUpdated(LocalDateTime.now());
            inventoryRepository.save(inventory);

            // log stock movement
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

        // 6. generate invoice
        SaleInvoice invoice = new SaleInvoice();
        invoice.setSale(savedSale);
        invoice.setPayment(payment);
        invoice.setFirm(firm);
        invoice.setStaff(staff);
        SaleInvoice savedInvoice = saleInvoiceRepository.save(invoice);

        return new SaleResponseDTO(
                savedSale.getSaleId(),
                customer.getCustId(), customer.getName(),
                firm.getFirmId(), firm.getName(),
                staff.getStaffId(), staff.getName(),
                savedSale.getSaleDate(),
                lineResponses,
                payment != null ? paymentService.toResponse(payment) : null,
                Math.toIntExact(savedInvoice.getInvoiceId())
        );
    }

    public SaleResponseDTO getById(Integer saleId) {
        Sale sale = saleRepository.findById(saleId)
                .orElseThrow(() -> new RuntimeException("Sale not found: " + saleId));
        return buildResponse(sale);
    }

    public List<SaleResponseDTO> getByFirm(Integer firmId) {
        return saleRepository.findByFirmId(firmId)
                .stream().map(this::buildResponse).toList();
    }

    public List<SaleResponseDTO> getByCustomer(Integer custId) {
        return saleRepository.findByCustomerId(custId)
                .stream().map(this::buildResponse).toList();
    }

    public List<SaleResponseDTO> getByDateRange(LocalDate from, LocalDate to) {
        return saleRepository.findBySaleDateBetween(from, to)
                .stream().map(this::buildResponse).toList();
    }

    public void cancelSale(Integer saleId) {
        Sale sale = saleRepository.findById(saleId)
                .orElseThrow(() -> new RuntimeException("Sale not found: " + saleId));

        List<SaleLine> lines = saleLineRepository.findBySaleId(saleId);
        for (SaleLine line : lines) {
            Inventory inventory = inventoryRepository
                    .findByBatchIdAndFirmId(
                            line.getBatch().getBatchId(),
                            sale.getFirm().getFirmId())
                    .orElseThrow(() -> new RuntimeException("Inventory not found"));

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
            paymentService.cancelPayment(sale.getPayment().getPaymentId());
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
                .findBySaleId(sale.getSaleId())
                .orElse(null);

        return new SaleResponseDTO(
                sale.getSaleId(),
                sale.getCustomer().getCustId(),
                sale.getCustomer().getName(),
                sale.getFirm().getFirmId(),
                sale.getFirm().getName(),
                sale.getStaff().getStaffId(),
                sale.getStaff().getName(),
                sale.getSaleDate(), lines,
                sale.getPayment() != null ?
                        paymentService.toResponse(sale.getPayment()) : null,
                Math.toIntExact(invoice != null ? invoice.getInvoiceId() : null)
        );
    }
}
