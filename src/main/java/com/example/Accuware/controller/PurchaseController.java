package com.example.Accuware.controller;

import com.example.Accuware.dto.PurchaseRequestDTO;
import com.example.Accuware.dto.PurchaseResponseDTO;
import com.example.Accuware.service.PurchaseService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

// controller/PurchaseController.java
@RestController
@RequestMapping("/api/purchases")
@RequiredArgsConstructor
public class PurchaseController {

    private final PurchaseService purchaseService;

    @PostMapping
    public ResponseEntity<PurchaseResponseDTO> add(@RequestBody PurchaseRequestDTO dto) {
        return ResponseEntity.ok(purchaseService.addPurchase(dto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PurchaseResponseDTO> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(purchaseService.getById(id));
    }

    @GetMapping("/firm/{firmId}")
    public ResponseEntity<List<PurchaseResponseDTO>> getByFirm(@PathVariable Integer firmId) {
        return ResponseEntity.ok(purchaseService.getByFirm(firmId));
    }

    @GetMapping("/supplier/{supplierId}")
    public ResponseEntity<List<PurchaseResponseDTO>> getBySupplier(
            @PathVariable Integer supplierId) {
        return ResponseEntity.ok(purchaseService.getBySupplier(supplierId));
    }

    @GetMapping("/range")
    public ResponseEntity<List<PurchaseResponseDTO>> getByDateRange(
            @RequestParam LocalDate from,
            @RequestParam LocalDate to) {
        return ResponseEntity.ok(purchaseService.getByDateRange(from, to));
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<Void> cancel(@PathVariable Integer id) {
        purchaseService.cancelPurchase(id);
        return ResponseEntity.noContent().build();
    }
}
