package com.example.Accuware.controller;

import com.example.Accuware.dto.SaleRequestDTO;
import com.example.Accuware.dto.SaleResponseDTO;
import com.example.Accuware.service.SaleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

// controller/SaleController.java
@RestController
@RequestMapping("/api/sales")
@RequiredArgsConstructor
public class SaleController {

    private final SaleService saleService;

    @PostMapping
    public ResponseEntity<SaleResponseDTO> add(@RequestBody SaleRequestDTO dto) {
        return ResponseEntity.ok(saleService.addSale(dto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SaleResponseDTO> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(saleService.getById(id));
    }

    @GetMapping("/firm/{firmId}")
    public ResponseEntity<List<SaleResponseDTO>> getByFirm(@PathVariable Integer firmId) {
        return ResponseEntity.ok(saleService.getByFirm(firmId));
    }

    @GetMapping("/customer/{custId}")
    public ResponseEntity<List<SaleResponseDTO>> getByCustomer(@PathVariable Integer custId) {
        return ResponseEntity.ok(saleService.getByCustomer(custId));
    }

    @GetMapping("/range")
    public ResponseEntity<List<SaleResponseDTO>> getByDateRange(
            @RequestParam LocalDate from,
            @RequestParam LocalDate to) {
        return ResponseEntity.ok(saleService.getByDateRange(from, to));
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<Void> cancel(@PathVariable Integer id) {
        saleService.cancelSale(id);
        return ResponseEntity.noContent().build();
    }
}
