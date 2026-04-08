package com.example.Accuware.controller;

import com.example.Accuware.dto.PurchaseRequestDTO;
import com.example.Accuware.dto.PurchaseResponseDTO;
import com.example.Accuware.service.PurchaseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

// controller/PurchaseController.java
@RestController
@RequestMapping("/api/purchases")
@RequiredArgsConstructor
public class PurchaseController {

    private final PurchaseService purchaseService;

    @PostMapping
    public ResponseEntity<PurchaseResponseDTO> add(
            @Valid @RequestBody PurchaseRequestDTO dto,
            @RequestParam Integer firmId) {
        return ResponseEntity.ok(purchaseService.addPurchase(dto, firmId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PurchaseResponseDTO> getById(
            @PathVariable Integer id,
            @RequestParam Integer firmId) {
        return ResponseEntity.ok(purchaseService.getById(id, firmId));
    }

    @GetMapping("/firm/{firmId}")
    public ResponseEntity<Page<PurchaseResponseDTO>> getByFirm(
            @PathVariable Integer firmId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(purchaseService.getByFirm(
            firmId, PageRequest.of(page, size, Sort.by("purchaseDate").descending())));
    }

    @GetMapping("/supplier/{supplierId}")
    public ResponseEntity<Page<PurchaseResponseDTO>> getBySupplier(
            @PathVariable Integer supplierId,
            @RequestParam Integer firmId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(purchaseService.getBySupplier(
            supplierId, firmId, PageRequest.of(page, size, Sort.by("purchaseDate").descending())));
    }

    @GetMapping("/range")
    public ResponseEntity<Page<PurchaseResponseDTO>> getByDateRange(
            @RequestParam Integer firmId,
            @RequestParam LocalDate from,
            @RequestParam LocalDate to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(purchaseService.getByDateRange(
            firmId, from, to, PageRequest.of(page, size, Sort.by("purchaseDate").descending())));
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<Void> cancel(
            @PathVariable Integer id,
            @RequestParam Integer firmId) {
        purchaseService.cancelPurchase(id, firmId);
        return ResponseEntity.noContent().build();
    }
}
