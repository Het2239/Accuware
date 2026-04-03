package com.example.Accuware.controller;

import com.example.Accuware.dto.ProductRequestDTO;
import com.example.Accuware.dto.ProductResponseDTO;
import com.example.Accuware.service.ProductService;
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
    public ResponseEntity<ProductResponseDTO> add(@RequestBody ProductRequestDTO dto) {
        return ResponseEntity.ok(productService.addProduct(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductResponseDTO> update(
            @PathVariable Integer id,
            @RequestBody ProductRequestDTO dto) {
        return ResponseEntity.ok(productService.updateProduct(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponseDTO> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(productService.getById(id));
    }

    @GetMapping
    public ResponseEntity<List<ProductResponseDTO>> getAll() {
        return ResponseEntity.ok(productService.getAll());
    }

    @GetMapping("/search")
    public ResponseEntity<List<ProductResponseDTO>> search(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) String hsn) {
        if (name != null) return ResponseEntity.ok(productService.searchByName(name));
        if (brand != null) return ResponseEntity.ok(productService.searchByBrand(brand));
        if (hsn != null) return ResponseEntity.ok(productService.searchByHsn(hsn));
        return ResponseEntity.ok(productService.getAll());
    }

    @GetMapping("/category/{catId}")
    public ResponseEntity<List<ProductResponseDTO>> getByCategory(@PathVariable Integer catId) {
        return ResponseEntity.ok(productService.getByCategory(catId));
    }
}
