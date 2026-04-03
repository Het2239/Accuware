package com.example.Accuware.controller;

import com.example.Accuware.dto.PaymentMethodRequestDTO;
import com.example.Accuware.dto.PaymentMethodResponseDTO;
import com.example.Accuware.service.PaymentMethodService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// controller/PaymentMethodController.java
@RestController
@RequestMapping("/api/payment-methods")
@RequiredArgsConstructor
public class PaymentMethodController {

    private final PaymentMethodService paymentMethodService;

    @PostMapping
    public ResponseEntity<PaymentMethodResponseDTO> add(
            @RequestBody PaymentMethodRequestDTO dto) {
        return ResponseEntity.ok(paymentMethodService.addMethod(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PaymentMethodResponseDTO> update(
            @PathVariable Integer id,
            @RequestBody PaymentMethodRequestDTO dto) {
        return ResponseEntity.ok(paymentMethodService.updateMethod(id, dto));
    }

    @PutMapping("/{id}/deactivate")
    public ResponseEntity<PaymentMethodResponseDTO> deactivate(
            @PathVariable Integer id) {
        return ResponseEntity.ok(paymentMethodService.deactivate(id));
    }

    @GetMapping
    public ResponseEntity<List<PaymentMethodResponseDTO>> getByEntity(
            @RequestParam String entityType,
            @RequestParam Integer entityId) {
        return ResponseEntity.ok(
                paymentMethodService.getByEntity(entityType, entityId));
    }

    @GetMapping("/active")
    public ResponseEntity<List<PaymentMethodResponseDTO>> getActiveByEntity(
            @RequestParam String entityType,
            @RequestParam Integer entityId) {
        return ResponseEntity.ok(
                paymentMethodService.getActiveByEntity(entityType, entityId));
    }
}
