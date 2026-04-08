package com.example.Accuware.controller;

import com.example.Accuware.dto.PaymentRequestDTO;
import com.example.Accuware.dto.PaymentResponseDTO;
import com.example.Accuware.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// controller/PaymentController.java
@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    public ResponseEntity<PaymentResponseDTO> add(
            @Valid @RequestBody PaymentRequestDTO dto) {
        return ResponseEntity.ok(paymentService.addPayment(dto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PaymentResponseDTO> getById(
            @PathVariable Integer id,
            @RequestParam Integer firmId) {
        return ResponseEntity.ok(paymentService.toResponse(paymentService.getById(id, firmId)));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<PaymentResponseDTO>> getByStatus(
            @PathVariable String status,
            @RequestParam Integer firmId) {
        return ResponseEntity.ok(paymentService.getByStatus(status, firmId));
    }

    @GetMapping("/overdue")
    public ResponseEntity<List<PaymentResponseDTO>> getOverdue(
            @RequestParam Integer firmId) {
        return ResponseEntity.ok(paymentService.getOverdue(firmId));
    }

    @GetMapping("/outstanding")
    public ResponseEntity<List<PaymentResponseDTO>> getOutstanding(
            @RequestParam Integer firmId) {
        return ResponseEntity.ok(paymentService.getOutstanding(firmId));
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<Void> cancel(
            @PathVariable Integer id,
            @RequestParam Integer firmId) {
        paymentService.cancelPayment(id, firmId);
        return ResponseEntity.noContent().build();
    }
}
