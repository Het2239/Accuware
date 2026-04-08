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

    @GetMapping("/{inventoryId}")
    public ResponseEntity<InventoryResponseDTO> getById(
            @PathVariable Integer inventoryId,
            @RequestParam Integer firmId) {
        return ResponseEntity.ok(inventoryService.getById(inventoryId, firmId));
    }

    @GetMapping
    public ResponseEntity<List<InventoryResponseDTO>> getByFirm(
            @RequestParam Integer firmId) {
        return ResponseEntity.ok(inventoryService.getByFirm(firmId));
    }

    @GetMapping("/low-stock")
    public ResponseEntity<List<InventoryResponseDTO>> getLowStock(
            @RequestParam Integer firmId,
            @RequestParam Integer threshold) {
        return ResponseEntity.ok(inventoryService.getLowStock(firmId, threshold));
    }

    @PutMapping("/{inventoryId}/reserve")
    public ResponseEntity<InventoryResponseDTO> reserve(
            @PathVariable Integer inventoryId,
            @RequestParam Integer qty,
            @RequestParam Integer firmId) {
        return ResponseEntity.ok(
            inventoryService.reserveStock(inventoryId, qty, firmId));
    }

    @PutMapping("/{inventoryId}/release")
    public ResponseEntity<InventoryResponseDTO> release(
            @PathVariable Integer inventoryId,
            @RequestParam Integer qty,
            @RequestParam Integer firmId) {
        return ResponseEntity.ok(
            inventoryService.releaseReservation(inventoryId, qty, firmId));
    }

    @GetMapping("/expired")
    public ResponseEntity<List<InventoryResponseDTO>> getExpired(
            @RequestParam Integer firmId) {
        return ResponseEntity.ok(inventoryService.getExpiredStock(firmId));
    }

    @GetMapping("/movements/range")
    public ResponseEntity<List<StockMovementResponseDTO>> getMovementsByRange(
            @RequestParam Integer firmId,
            @RequestParam LocalDateTime from,
            @RequestParam LocalDateTime to) {
        return ResponseEntity.ok(
            inventoryService.getMovementsByDateRange(from, to, firmId));
    }
}
