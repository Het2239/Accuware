package com.example.Accuware.controller;

import com.example.Accuware.dto.CustomerRequestDTO;
import com.example.Accuware.dto.CustomerResponseDTO;
import com.example.Accuware.service.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// controller/CustomerController.java
@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    @PostMapping
    public ResponseEntity<CustomerResponseDTO> add(
            @Valid @RequestBody CustomerRequestDTO dto,
            @RequestParam Integer firmId) {
        return ResponseEntity.ok(customerService.addCustomerToFirm(dto, firmId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CustomerResponseDTO> update(
            @PathVariable Integer id,
            @Valid @RequestBody CustomerRequestDTO dto,
            @RequestParam Integer firmId) {
        return ResponseEntity.ok(customerService.updateCustomer(id, dto, firmId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivate(
            @PathVariable Integer id,
            @RequestParam Integer firmId) {
        customerService.deactivateCustomer(id, firmId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponseDTO> getById(
            @PathVariable Integer id,
            @RequestParam Integer firmId) {
        return ResponseEntity.ok(customerService.getById(id, firmId));
    }

    @GetMapping
    public ResponseEntity<List<CustomerResponseDTO>> getByFirm(
            @RequestParam Integer firmId) {
        return ResponseEntity.ok(customerService.getByFirm(firmId));
    }

    @GetMapping("/search")
    public ResponseEntity<List<CustomerResponseDTO>> search(
            @RequestParam String name,
            @RequestParam Integer firmId) {
        return ResponseEntity.ok(customerService.searchByName(name, firmId));
    }
}