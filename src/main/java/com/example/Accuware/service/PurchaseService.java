package com.example.Accuware.service;

import com.example.Accuware.dto.*;
import com.example.Accuware.entity.*;
import com.example.Accuware.repository.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.example.Accuware.exception.BusinessException;
import com.example.Accuware.exception.ResourceNotFoundException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class PurchaseService {

    private final PurchaseRepository purchaseRepository;
    private final PurchaseLineRepository purchaseLineRepository;
    private final PurchaseInvoiceRepository purchaseInvoiceRepository;
    private final SupplierRepository supplierRepository;
    private final FirmRepository firmRepository;
    private final InventoryRepository inventoryRepository;
    private final StockMovementRepository stockMovementRepository;
    private final PaymentService paymentService;
    private final BatchService batchService;
    private final StaffService staffService;
    private final InvoiceNumberService invoiceNumberService;

    public PurchaseResponseDTO addPurchase(PurchaseRequestDTO dto, Integer firmId) {
        Staff staff = staffService.verifyAndGetCurrentStaff(firmId);

        Supplier supplier = supplierRepository.findById(dto.getSupplierId())
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found: " + dto.getSupplierId()));
        Firm firm = firmRepository.findById(firmId)
                .orElseThrow(() -> new ResourceNotFoundException("Firm not found: " + firmId));

        Payment payment = null;
        if (dto.getPayment() != null) {
            payment = paymentService.createPayment(dto.getPayment());
        }

        Purchase purchase = new Purchase();
        purchase.setSupplier(supplier);
        purchase.setFirm(firm);
        purchase.setStaff(staff);
        purchase.setPayment(payment);
        purchase.setStatus("active");
        purchase.setPurchaseDate(
                dto.getPurchaseDate() != null ? dto.getPurchaseDate() : LocalDate.now()
        );
        Purchase savedPurchase = purchaseRepository.save(purchase);

        List<PurchaseLineResponseDTO> lineResponses = new ArrayList<>();
        for (PurchaseLineRequestDTO lineDto : dto.getLines()) {
            BatchRequestDTO batchDto = new BatchRequestDTO();
            batchDto.setPid(lineDto.getPid());
            batchDto.setExpiryDate(lineDto.getExpiryDate());
            batchDto.setMrp(lineDto.getMrp());
            batchDto.setWeight(lineDto.getWeight());
            batchDto.setPurchasePrice(lineDto.getPurchasePrice());
            batchDto.setSellingPrice(lineDto.getSellingPrice());
            Batch batch = batchService.findOrCreate(batchDto);

            PurchaseLine line = new PurchaseLine();
            line.setPurchase(savedPurchase);
            line.setBatch(batch);
            line.setQty(lineDto.getQty());
            line.setUnitPrice(lineDto.getUnitPrice());
            purchaseLineRepository.save(line);

            Inventory inventory = inventoryRepository
                    .findByBatchIdAndFirmIdForUpdate(batch.getBatchId(), firm.getFirmId())
                    .orElseGet(() -> {
                        Inventory newInv = new Inventory();
                        newInv.setBatch(batch);
                        newInv.setFirm(firm);
                        newInv.setQtyAvailable(0);
                        newInv.setQtyReserved(0);
                        newInv.setLastUpdated(LocalDateTime.now());
                        return inventoryRepository.save(newInv);
                    });

            inventory.setQtyAvailable(inventory.getQtyAvailable() + lineDto.getQty());
            inventory.setLastUpdated(LocalDateTime.now());
            inventoryRepository.save(inventory);

            StockMovement movement = new StockMovement();
            movement.setInventory(inventory);
            movement.setStaff(staff);
            movement.setMovementDate(LocalDateTime.now());
            movement.setQty(lineDto.getQty());
            movement.setMovementType("purchase");
            movement.setReferenceId(savedPurchase.getPurchaseId());
            movement.setReferenceType("purchase");
            movement.setNote("Purchase recorded");
            stockMovementRepository.save(movement);

            lineResponses.add(new PurchaseLineResponseDTO(
                    line.getLineId(), batch.getBatchId(),
                    batch.getProduct().getName(), batch.getProduct().getBrand(),
                    line.getQty(), line.getUnitPrice()
            ));
        }

        PurchaseInvoice invoice = new PurchaseInvoice();
        invoice.setPurchase(savedPurchase);
        invoice.setPayment(payment);
        invoice.setFirm(firm);
        invoice.setStaff(staff);
        invoice.setInvoiceNumber(
            invoiceNumberService.generatePurchaseInvoiceNumber(firm.getFirmId()));
        PurchaseInvoice savedInvoice = purchaseInvoiceRepository.save(invoice);

        return buildResponse(savedPurchase, lineResponses, payment, savedInvoice);
    }

    public PurchaseResponseDTO getById(Integer purchaseId, Integer firmId) {
        staffService.verifyAndGetCurrentStaff(firmId);
        Purchase purchase = purchaseRepository.findByIdAndFirmId(purchaseId, firmId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Purchase not found or does not belong to your firm: " + purchaseId));
        return buildResponse(purchase);
    }

    public Page<PurchaseResponseDTO> getByFirm(Integer firmId, Pageable pageable) {
        staffService.verifyAndGetCurrentStaff(firmId);
        return purchaseRepository.findActiveByFirmId(firmId, pageable)
                .map(this::buildResponse);
    }

    public Page<PurchaseResponseDTO> getBySupplier(Integer supplierId, Integer firmId, Pageable pageable) {
        staffService.verifyAndGetCurrentStaff(firmId);
        // Assuming we rely on firmId mapped lookup
        return purchaseRepository.findActiveByFirmId(firmId, pageable)
                .map(this::buildResponse);
    }

    public Page<PurchaseResponseDTO> getByDateRange(Integer firmId, LocalDate from, LocalDate to, Pageable pageable) {
        staffService.verifyAndGetCurrentStaff(firmId);
        return purchaseRepository.findActiveByFirmIdAndDateRange(firmId, from, to, pageable)
                .map(this::buildResponse);
    }

    public void cancelPurchase(Integer purchaseId, Integer firmId) {
        staffService.verifyAndGetCurrentStaff(firmId);
        Purchase purchase = purchaseRepository.findByIdAndFirmId(purchaseId, firmId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Purchase not found or does not belong to your firm: " + purchaseId));

        if ("cancelled".equals(purchase.getStatus())) {
            throw new BusinessException("Purchase is already cancelled");
        }
        purchase.setStatus("cancelled");
        purchaseRepository.save(purchase);

        List<PurchaseLine> lines = purchaseLineRepository.findByPurchaseId(purchaseId);
        for (PurchaseLine line : lines) {
            Inventory inventory = inventoryRepository
                    .findByBatchIdAndFirmIdForUpdate(
                            line.getBatch().getBatchId(),
                            purchase.getFirm().getFirmId())
                    .orElseThrow(() -> new ResourceNotFoundException("Inventory not found"));

            inventory.setQtyAvailable(inventory.getQtyAvailable() - line.getQty());
            inventory.setLastUpdated(LocalDateTime.now());
            inventoryRepository.save(inventory);

            StockMovement reversal = new StockMovement();
            reversal.setInventory(inventory);
            reversal.setStaff(purchase.getStaff());
            reversal.setMovementDate(LocalDateTime.now());
            reversal.setQty(-line.getQty());
            reversal.setMovementType("adjustment");
            reversal.setReferenceId(purchaseId);
            reversal.setReferenceType("purchase");
            reversal.setNote("Purchase cancelled — stock reversed");
            stockMovementRepository.save(reversal);
        }

        if (purchase.getPayment() != null) {
            paymentService.cancelPayment(purchase.getPayment().getPaymentId(), firmId);
        }
    }

    private PurchaseResponseDTO buildResponse(Purchase purchase) {
        List<PurchaseLineResponseDTO> lines = purchaseLineRepository
                .findByPurchaseId(purchase.getPurchaseId())
                .stream()
                .map(l -> new PurchaseLineResponseDTO(
                        l.getLineId(), l.getBatch().getBatchId(),
                        l.getBatch().getProduct().getName(),
                        l.getBatch().getProduct().getBrand(),
                        l.getQty(), l.getUnitPrice()
                )).toList();

        PurchaseInvoice invoice = purchaseInvoiceRepository
                .findByPurchaseId(purchase.getPurchaseId())
                .orElse(null);

        return buildResponse(purchase, lines, purchase.getPayment(), invoice);
    }

    private PurchaseResponseDTO buildResponse(Purchase purchase,
            List<PurchaseLineResponseDTO> lines, Payment payment,
            PurchaseInvoice invoice) {
        return new PurchaseResponseDTO(
                purchase.getPurchaseId(),
                purchase.getSupplier().getSupplierId(),
                purchase.getSupplier().getName(),
                purchase.getFirm().getFirmId(),
                purchase.getFirm().getName(),
                purchase.getStaff().getStaffId(),
                purchase.getStaff().getName(),
                purchase.getPurchaseDate(),
                purchase.getStatus(),
                lines,
                payment != null ? paymentService.toResponse(payment) : null,
                invoice != null ? invoice.getInvoiceId() : null,
                invoice != null ? invoice.getInvoiceNumber() : null
        );
    }
}
