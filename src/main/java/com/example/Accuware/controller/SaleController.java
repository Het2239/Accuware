package com.example.Accuware.controller;

import com.example.Accuware.dto.SaleRequestDTO;
import com.example.Accuware.dto.SaleResponseDTO;
import com.example.Accuware.service.SaleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

// controller/SaleController.java
@RestController
@RequestMapping("/api/sales")
@RequiredArgsConstructor
public class SaleController {

    private final SaleService saleService;

    @PostMapping
    public ResponseEntity<SaleResponseDTO> add(
            @Valid @RequestBody SaleRequestDTO dto,
            @RequestParam Integer firmId) {
        return ResponseEntity.ok(saleService.addSale(dto, firmId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SaleResponseDTO> getById(
            @PathVariable Integer id,
            @RequestParam Integer firmId) {
        return ResponseEntity.ok(saleService.getById(id, firmId));
    }

    @GetMapping("/firm/{firmId}")
    public ResponseEntity<Page<SaleResponseDTO>> getByFirm(
            @PathVariable Integer firmId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(saleService.getByFirm(
            firmId, PageRequest.of(page, size, Sort.by("saleDate").descending())));
    }

    @GetMapping("/customer/{custId}")
    public ResponseEntity<Page<SaleResponseDTO>> getByCustomer(
            @PathVariable Integer custId,
            @RequestParam Integer firmId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(saleService.getByCustomer(
            custId, firmId, PageRequest.of(page, size, Sort.by("saleDate").descending())));
    }

    @GetMapping("/range")
    public ResponseEntity<Page<SaleResponseDTO>> getByDateRange(
            @RequestParam Integer firmId,
            @RequestParam LocalDate from,
            @RequestParam LocalDate to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(saleService.getByDateRange(
            firmId, from, to, PageRequest.of(page, size, Sort.by("saleDate").descending())));
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<Void> cancel(
            @PathVariable Integer id,
            @RequestParam Integer firmId) {
        saleService.cancelSale(id, firmId);
        return ResponseEntity.noContent().build();
    }
}
