package com.example.Accuware.controller;

import com.example.Accuware.dto.TransactionRequestDTO;
import com.example.Accuware.dto.TransactionResponseDTO;
import com.example.Accuware.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// controller/TransactionController.java
@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping
    public ResponseEntity<TransactionResponseDTO> add(
            @Valid @RequestBody TransactionRequestDTO dto,
            @RequestParam Integer firmId) {
        return ResponseEntity.ok(transactionService.addTransaction(dto, firmId));
    }
}
