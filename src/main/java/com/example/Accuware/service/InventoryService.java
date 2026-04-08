package com.example.Accuware.service;

import com.example.Accuware.dto.InventoryResponseDTO;
import com.example.Accuware.dto.StockMovementResponseDTO;
import com.example.Accuware.entity.Inventory;
import com.example.Accuware.entity.StockMovement;
import com.example.Accuware.exception.UnauthorizedAccessException;
import com.example.Accuware.exception.InsufficientStockException;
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
    private final StaffService staffService;

    public InventoryResponseDTO getById(Integer inventoryId, Integer firmId) {
        staffService.verifyAndGetCurrentStaff(firmId);
        return inventoryRepository.findByIdAndFirmId(inventoryId, firmId)
                .map(this::toResponse)
                .orElseThrow(() -> new UnauthorizedAccessException(
                    "Inventory does not belong to your firm or does not exist"));
    }

    public List<InventoryResponseDTO> getByFirm(Integer firmId) {
        staffService.verifyAndGetCurrentStaff(firmId);
        return inventoryRepository.findByFirmId(firmId)
                .stream().map(this::toResponse).toList();
    }

    public List<InventoryResponseDTO> getLowStock(Integer firmId, Integer threshold) {
        staffService.verifyAndGetCurrentStaff(firmId);
        return inventoryRepository.findLowStock(firmId, threshold)
                .stream().map(this::toResponse).toList();
    }

    public InventoryResponseDTO reserveStock(
            Integer inventoryId, Integer qty, Integer firmId) {
        staffService.verifyAndGetCurrentStaff(firmId);
        Inventory inventory = inventoryRepository.findByIdAndFirmId(inventoryId, firmId)
            .orElseThrow(() -> new UnauthorizedAccessException(
                "Inventory does not belong to your firm"));
        if (inventory.getQtyAvailable() < qty) {
            throw new InsufficientStockException("Insufficient stock to reserve");
        }
        inventory.setQtyAvailable(inventory.getQtyAvailable() - qty);
        inventory.setQtyReserved(inventory.getQtyReserved() + qty);
        inventory.setLastUpdated(LocalDateTime.now());
        return toResponse(inventoryRepository.save(inventory));
    }

    public InventoryResponseDTO releaseReservation(
            Integer inventoryId, Integer qty, Integer firmId) {
        staffService.verifyAndGetCurrentStaff(firmId);
        Inventory inventory = inventoryRepository.findByIdAndFirmId(inventoryId, firmId)
            .orElseThrow(() -> new UnauthorizedAccessException(
                "Inventory does not belong to your firm"));
        inventory.setQtyReserved(inventory.getQtyReserved() - qty);
        inventory.setQtyAvailable(inventory.getQtyAvailable() + qty);
        inventory.setLastUpdated(LocalDateTime.now());
        return toResponse(inventoryRepository.save(inventory));
    }

    public List<InventoryResponseDTO> getExpiredStock(Integer firmId) {
        staffService.verifyAndGetCurrentStaff(firmId);
        return inventoryRepository.findExpiredStockByFirmId(LocalDate.now(), firmId)
            .stream().map(this::toResponse).toList();
    }

    public List<StockMovementResponseDTO> getMovementsByDateRange(
            LocalDateTime from, LocalDateTime to, Integer firmId) {
        staffService.verifyAndGetCurrentStaff(firmId);
        return stockMovementRepository.findByMovementDateBetween(from, to)
            .stream()
            .filter(m -> m.getInventory().getFirm().getFirmId().equals(firmId))
            .map(this::toMovementResponse)
            .toList();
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
                m.getMovementId(), m.getInventory().getInventoryId(),
                m.getStaff() != null ? m.getStaff().getStaffId() : null,
                m.getStaff() != null ? m.getStaff().getName() : null,
                m.getMovementDate(), m.getQty(), m.getMovementType(),
                m.getReferenceId(), m.getReferenceType(), m.getNote()
        );
    }
}
