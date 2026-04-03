package com.example.Accuware.service;

import com.example.Accuware.dto.*;
import com.example.Accuware.entity.*;
import com.example.Accuware.repository.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// service/PurchaseService.java
@Service
@RequiredArgsConstructor
@Transactional
public class PurchaseService {

    private final PurchaseRepository purchaseRepository;
    private final PurchaseLineRepository purchaseLineRepository;
    private final PurchaseInvoiceRepository purchaseInvoiceRepository;
    private final SupplierRepository supplierRepository;
    private final FirmRepository firmRepository;
    private final StaffRepository staffRepository;
    private final InventoryRepository inventoryRepository;
    private final StockMovementRepository stockMovementRepository;
    private final PaymentService paymentService;
    private final BatchService batchService;

    public PurchaseResponseDTO addPurchase(PurchaseRequestDTO dto) {

        // 1. validate header entities
        Supplier supplier = supplierRepository.findById(dto.getSupplierId())
                .orElseThrow(() -> new RuntimeException("Supplier not found"));
        Firm firm = firmRepository.findById(dto.getFirmId())
                .orElseThrow(() -> new RuntimeException("Firm not found"));
        Staff staff = staffRepository.findById(dto.getStaffId())
                .orElseThrow(() -> new RuntimeException("Staff not found"));

        // 2. create payment if provided
        Payment payment = null;
        if (dto.getPayment() != null) {
            payment = paymentService.createPayment(dto.getPayment());
        }

        // 3. save purchase header
        Purchase purchase = new Purchase();
        purchase.setSupplier(supplier);
        purchase.setFirm(firm);
        purchase.setStaff(staff);
        purchase.setPayment(payment);
        purchase.setPurchaseDate(
                dto.getPurchaseDate() != null ? dto.getPurchaseDate() : LocalDate.now()
        );
        Purchase savedPurchase = purchaseRepository.save(purchase);

        // 4. process each line
        List<PurchaseLineResponseDTO> lineResponses = new ArrayList<>();
        for (PurchaseLineRequestDTO lineDto : dto.getLines()) {

            // find or create batch based on candidate key
            BatchRequestDTO batchDto = new BatchRequestDTO();
            batchDto.setPid(lineDto.getPid());
            batchDto.setExpiryDate(lineDto.getExpiryDate());
            batchDto.setMrp(lineDto.getMrp());
            batchDto.setWeight(lineDto.getWeight());
            batchDto.setPurchasePrice(lineDto.getPurchasePrice());
            batchDto.setSellingPrice(lineDto.getSellingPrice());
            Batch batch = batchService.findOrCreate(batchDto);

            // save purchase line
            PurchaseLine line = new PurchaseLine();
            line.setPurchase(savedPurchase);
            line.setBatch(batch);
            line.setQty(lineDto.getQty());
            line.setUnitPrice(lineDto.getUnitPrice());
            purchaseLineRepository.save(line);

            // update inventory
            Inventory inventory = inventoryRepository
                    .findByBatchIdAndFirmId(batch.getBatchId(), firm.getFirmId())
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

            // log stock movement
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

        // 5. generate invoice
        PurchaseInvoice invoice = new PurchaseInvoice();
        invoice.setPurchase(savedPurchase);
        invoice.setPayment(payment);
        invoice.setFirm(firm);
        invoice.setStaff(staff);
        PurchaseInvoice savedInvoice = purchaseInvoiceRepository.save(invoice);

        return new PurchaseResponseDTO(
                savedPurchase.getPurchaseId(),
                supplier.getSupplierId(), supplier.getName(),
                firm.getFirmId(), firm.getName(),
                staff.getStaffId(), staff.getName(),
                savedPurchase.getPurchaseDate(),
                lineResponses,
                payment != null ? paymentService.toResponse(payment) : null,
                savedInvoice.getInvoiceId()
        );
    }

    public PurchaseResponseDTO getById(Integer purchaseId) {
        Purchase purchase = purchaseRepository.findById(purchaseId)
                .orElseThrow(() -> new RuntimeException("Purchase not found: " + purchaseId));
        return buildResponse(purchase);
    }

    public List<PurchaseResponseDTO> getByFirm(Integer firmId) {
        return purchaseRepository.findByFirmId(firmId)
                .stream().map(this::buildResponse).toList();
    }

    public List<PurchaseResponseDTO> getBySupplier(Integer supplierId) {
        return purchaseRepository.findBySupplierId(supplierId)
                .stream().map(this::buildResponse).toList();
    }

    public List<PurchaseResponseDTO> getByDateRange(LocalDate from, LocalDate to) {
        return purchaseRepository.findByPurchaseDateBetween(from, to)
                .stream().map(this::buildResponse).toList();
    }

    public void cancelPurchase(Integer purchaseId) {
        Purchase purchase = purchaseRepository.findById(purchaseId)
                .orElseThrow(() -> new RuntimeException("Purchase not found: " + purchaseId));

        // reverse stock movements
        List<PurchaseLine> lines = purchaseLineRepository.findByPurchaseId(purchaseId);
        for (PurchaseLine line : lines) {
            Inventory inventory = inventoryRepository
                    .findByBatchIdAndFirmId(
                            line.getBatch().getBatchId(),
                            purchase.getFirm().getFirmId())
                    .orElseThrow(() -> new RuntimeException("Inventory not found"));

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

        // cancel payment if exists
        if (purchase.getPayment() != null) {
            paymentService.cancelPayment(purchase.getPayment().getPaymentId());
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

        return new PurchaseResponseDTO(
                purchase.getPurchaseId(),
                purchase.getSupplier().getSupplierId(),
                purchase.getSupplier().getName(),
                purchase.getFirm().getFirmId(),
                purchase.getFirm().getName(),
                purchase.getStaff().getStaffId(),
                purchase.getStaff().getName(),
                purchase.getPurchaseDate(), lines,
                purchase.getPayment() != null ?
                        paymentService.toResponse(purchase.getPayment()) : null,
                invoice != null ? invoice.getInvoiceId() : null
        );
    }
}
