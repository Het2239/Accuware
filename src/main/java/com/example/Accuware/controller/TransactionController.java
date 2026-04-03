package com.example.Accuware.controller;

import com.example.Accuware.dto.TransactionRequestDTO;
import com.example.Accuware.dto.TransactionResponseDTO;
import com.example.Accuware.dto.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

// controller/TransactionController.java
@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping
    public ResponseEntity<TransactionResponseDTO> add(
            @RequestBody TransactionRequestDTO dto) {
        return ResponseEntity.ok(transactionService.addTransaction(dto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TransactionResponseDTO> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(transactionService.getById(id));
    }

    @GetMapping("/payment/{paymentId}")
    public ResponseEntity<List<TransactionResponseDTO>> getByPayment(
            @PathVariable Integer paymentId) {
        return ResponseEntity.ok(transactionService.getByPayment(paymentId));
    }

    @GetMapping("/range")
    public ResponseEntity<List<TransactionResponseDTO>> getByDateRange(
            @RequestParam LocalDate from,
            @RequestParam LocalDate to) {
        return ResponseEntity.ok(transactionService.getByDateRange(from, to));
    }
}
