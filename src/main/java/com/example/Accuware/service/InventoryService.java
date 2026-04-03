package com.example.Accuware.service;

import com.example.Accuware.dto.InventoryResponseDTO;
import com.example.Accuware.dto.StockMovementResponseDTO;
import com.example.Accuware.entity.Inventory;
import com.example.Accuware.entity.StockMovement;
import com.example.Accuware.repository.InventoryRepository;
import com.example.Accuware.repository.StockMovementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

// service/InventoryService.java
@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final StockMovementRepository stockMovementRepository;

    public List<InventoryResponseDTO> getStockByFirm(Integer firmId) {
        return inventoryRepository.findByFirmId(firmId)
                .stream().map(this::toResponse).toList();
    }

    public InventoryResponseDTO getStockByBatchAndFirm(Integer batchId, Integer firmId) {
        return inventoryRepository.findByBatchIdAndFirmId(batchId, firmId)
                .map(this::toResponse)
                .orElseThrow(() -> new RuntimeException("Inventory record not found"));
    }

    public List<InventoryResponseDTO> getLowStock(Integer firmId, Integer threshold) {
        return inventoryRepository.findLowStock(firmId, threshold)
                .stream().map(this::toResponse).toList();
    }

    public List<InventoryResponseDTO> getExpiredStock() {
        return inventoryRepository.findExpiredStock(LocalDate.now())
                .stream().map(this::toResponse).toList();
    }

    public InventoryResponseDTO reserveStock(Integer inventoryId, Integer qty) {
        Inventory inventory = inventoryRepository.findById(inventoryId)
                .orElseThrow(() -> new RuntimeException("Inventory not found"));
        if (inventory.getQtyAvailable() < qty) {
            throw new RuntimeException("Insufficient stock to reserve");
        }
        inventory.setQtyAvailable(inventory.getQtyAvailable() - qty);
        inventory.setQtyReserved(inventory.getQtyReserved() + qty);
        inventory.setLastUpdated(LocalDateTime.now());
        return toResponse(inventoryRepository.save(inventory));
    }

    public InventoryResponseDTO releaseReservation(Integer inventoryId, Integer qty) {
        Inventory inventory = inventoryRepository.findById(inventoryId)
                .orElseThrow(() -> new RuntimeException("Inventory not found"));
        inventory.setQtyReserved(inventory.getQtyReserved() - qty);
        inventory.setQtyAvailable(inventory.getQtyAvailable() + qty);
        inventory.setLastUpdated(LocalDateTime.now());
        return toResponse(inventoryRepository.save(inventory));
    }

    public List<StockMovementResponseDTO> getMovementsByInventory(Integer inventoryId) {
        return stockMovementRepository.findByInventoryId(inventoryId)
                .stream().map(this::toMovementResponse).toList();
    }

    public List<StockMovementResponseDTO> getMovementsByDateRange(
            LocalDateTime from, LocalDateTime to) {
        return stockMovementRepository.findByMovementDateBetween(from, to)
                .stream().map(this::toMovementResponse).toList();
    }

    private InventoryResponseDTO toResponse(Inventory i) {
        return new InventoryResponseDTO(
                i.getInventoryId(),
                i.getBatch().getBatchId(),
                i.getBatch().getProduct().getName(),
                i.getBatch().getProduct().getBrand(),
                i.getBatch().getExpiryDate(),
                i.getBatch().getMrp(),
                i.getBatch().getSellingPrice(),
                i.getFirm().getFirmId(),
                i.getFirm().getName(),
                i.getQtyAvailable(),
                i.getQtyReserved(),
                i.getLastUpdated()
        );
    }

    private StockMovementResponseDTO toMovementResponse(StockMovement m) {
        return new StockMovementResponseDTO(
                m.getMovementId(),
                m.getInventory().getInventoryId(),
                m.getStaff() != null ? m.getStaff().getStaffId() : null,
                m.getStaff() != null ? m.getStaff().getName() : null,
                m.getMovementDate(),
                m.getQty(),
                m.getMovementType(),
                m.getReferenceId(),
                m.getReferenceType(),
                m.getNote()
        );
    }
}
