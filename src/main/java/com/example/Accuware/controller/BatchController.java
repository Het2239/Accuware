package com.example.Accuware.controller;

import com.example.Accuware.dto.BatchRequestDTO;
import com.example.Accuware.dto.BatchResponseDTO;
import com.example.Accuware.service.BatchService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// controller/BatchController.java
@RestController
@RequestMapping("/api/batches")
@RequiredArgsConstructor
public class BatchController {

    private final BatchService batchService;

    @PostMapping
    public ResponseEntity<BatchResponseDTO> add(@RequestBody BatchRequestDTO dto) {
        return ResponseEntity.ok(batchService.addBatch(dto));
    }

    @PutMapping("/{id}/correct")
    public ResponseEntity<BatchResponseDTO> correct(
            @PathVariable Integer id,
            @RequestBody BatchRequestDTO dto) {
        return ResponseEntity.ok(batchService.correctBatch(id, dto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BatchResponseDTO> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(batchService.getById(id));
    }

    @GetMapping("/product/{pid}")
    public ResponseEntity<List<BatchResponseDTO>> getByProduct(@PathVariable Integer pid) {
        return ResponseEntity.ok(batchService.getByProduct(pid));
    }

    @GetMapping("/active")
    public ResponseEntity<List<BatchResponseDTO>> getActive() {
        return ResponseEntity.ok(batchService.getActiveBatches());
    }

    @GetMapping("/expired")
    public ResponseEntity<List<BatchResponseDTO>> getExpired() {
        return ResponseEntity.ok(batchService.getExpiredBatches());
    }
}
