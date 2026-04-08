package com.example.Accuware.controller;

import com.example.Accuware.dto.SupplierRequestDTO;
import com.example.Accuware.dto.SupplierResponseDTO;
import com.example.Accuware.service.SupplierService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// controller/SupplierController.java
@RestController
@RequestMapping("/api/suppliers")
@RequiredArgsConstructor
public class SupplierController {

    private final SupplierService supplierService;

    @PostMapping
    public ResponseEntity<SupplierResponseDTO> add(
            @Valid @RequestBody SupplierRequestDTO dto,
            @RequestParam Integer firmId) {
        return ResponseEntity.ok(supplierService.addSupplierToFirm(dto, firmId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<SupplierResponseDTO> update(
            @PathVariable Integer id,
            @Valid @RequestBody SupplierRequestDTO dto,
            @RequestParam Integer firmId) {
        return ResponseEntity.ok(supplierService.updateSupplier(id, dto, firmId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivate(
            @PathVariable Integer id,
            @RequestParam Integer firmId) {
        supplierService.deactivateSupplier(id, firmId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<SupplierResponseDTO> getById(
            @PathVariable Integer id,
            @RequestParam Integer firmId) {
        return ResponseEntity.ok(supplierService.getById(id, firmId));
    }

    @GetMapping
    public ResponseEntity<List<SupplierResponseDTO>> getByFirm(
            @RequestParam Integer firmId) {
        return ResponseEntity.ok(supplierService.getByFirm(firmId));
    }

    @GetMapping("/search")
    public ResponseEntity<List<SupplierResponseDTO>> search(
            @RequestParam String name,
            @RequestParam Integer firmId) {
        return ResponseEntity.ok(supplierService.searchByName(name, firmId));
    }
}