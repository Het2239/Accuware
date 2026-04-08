package com.example.Accuware.controller;

import com.example.Accuware.dto.ProductRequestDTO;
import com.example.Accuware.dto.ProductResponseDTO;
import com.example.Accuware.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// controller/ProductController.java
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @PostMapping
    public ResponseEntity<ProductResponseDTO> add(
            @Valid @RequestBody ProductRequestDTO dto,
            @RequestParam Integer firmId) {
        return ResponseEntity.ok(productService.addProductToFirm(dto, firmId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductResponseDTO> update(
            @PathVariable Integer id,
            @Valid @RequestBody ProductRequestDTO dto,
            @RequestParam Integer firmId) {
        return ResponseEntity.ok(productService.updateProduct(id, dto, firmId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivate(
            @PathVariable Integer id,
            @RequestParam Integer firmId) {
        productService.deactivateProduct(id, firmId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponseDTO> getById(
            @PathVariable Integer id,
            @RequestParam Integer firmId) {
        return ResponseEntity.ok(productService.getById(id, firmId));
    }

    @GetMapping
    public ResponseEntity<List<ProductResponseDTO>> getByFirm(
            @RequestParam Integer firmId) {
        return ResponseEntity.ok(productService.getByFirm(firmId));
    }

    @GetMapping("/search")
    public ResponseEntity<List<ProductResponseDTO>> search(
            @RequestParam String name,
            @RequestParam Integer firmId) {
        return ResponseEntity.ok(productService.searchByName(name, firmId));
    }

    @GetMapping("/category/{catId}")
    public ResponseEntity<List<ProductResponseDTO>> getByCategory(
            @PathVariable Integer catId,
            @RequestParam Integer firmId) {
        return ResponseEntity.ok(productService.getByCategory(catId, firmId));
    }
}
