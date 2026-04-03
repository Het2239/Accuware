package com.example.Accuware.controller;

import com.example.Accuware.dto.PaymentResponseDTO;
import com.example.Accuware.service.PaymentService;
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

    @GetMapping("/{id}")
    public ResponseEntity<PaymentResponseDTO> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(paymentService.toResponse(
                paymentService.getById(id)));
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<Void> cancel(@PathVariable Integer id) {
        paymentService.cancelPayment(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/overdue")
    public ResponseEntity<List<PaymentResponseDTO>> getOverdue() {
        return ResponseEntity.ok(paymentService.getOverdue());
    }

    @GetMapping("/outstanding")
    public ResponseEntity<List<PaymentResponseDTO>> getOutstanding() {
        return ResponseEntity.ok(paymentService.getOutstanding());
    }
}
