package com.example.Accuware.controller;

import com.example.Accuware.dto.InventoryResponseDTO;
import com.example.Accuware.dto.StockMovementResponseDTO;
import com.example.Accuware.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

// controller/InventoryController.java
@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @GetMapping("/firm/{firmId}")
    public ResponseEntity<List<InventoryResponseDTO>> getByFirm(
            @PathVariable Integer firmId) {
        return ResponseEntity.ok(inventoryService.getStockByFirm(firmId));
    }

    @GetMapping("/batch/{batchId}/firm/{firmId}")
    public ResponseEntity<InventoryResponseDTO> getByBatchAndFirm(
            @PathVariable Integer batchId,
            @PathVariable Integer firmId) {
        return ResponseEntity.ok(
                inventoryService.getStockByBatchAndFirm(batchId, firmId));
    }

    @GetMapping("/low-stock/{firmId}")
    public ResponseEntity<List<InventoryResponseDTO>> getLowStock(
            @PathVariable Integer firmId,
            @RequestParam(defaultValue = "10") Integer threshold) {
        return ResponseEntity.ok(inventoryService.getLowStock(firmId, threshold));
    }

    @GetMapping("/expired")
    public ResponseEntity<List<InventoryResponseDTO>> getExpired() {
        return ResponseEntity.ok(inventoryService.getExpiredStock());
    }

    @PutMapping("/{inventoryId}/reserve")
    public ResponseEntity<InventoryResponseDTO> reserve(
            @PathVariable Integer inventoryId,
            @RequestParam Integer qty) {
        return ResponseEntity.ok(inventoryService.reserveStock(inventoryId, qty));
    }

    @PutMapping("/{inventoryId}/release")
    public ResponseEntity<InventoryResponseDTO> release(
            @PathVariable Integer inventoryId,
            @RequestParam Integer qty) {
        return ResponseEntity.ok(
                inventoryService.releaseReservation(inventoryId, qty));
    }

    @GetMapping("/{inventoryId}/movements")
    public ResponseEntity<List<StockMovementResponseDTO>> getMovements(
            @PathVariable Integer inventoryId) {
        return ResponseEntity.ok(
                inventoryService.getMovementsByInventory(inventoryId));
    }

    @GetMapping("/movements/range")
    public ResponseEntity<List<StockMovementResponseDTO>> getMovementsByRange(
            @RequestParam LocalDateTime from,
            @RequestParam LocalDateTime to) {
        return ResponseEntity.ok(
                inventoryService.getMovementsByDateRange(from, to));
    }
}
