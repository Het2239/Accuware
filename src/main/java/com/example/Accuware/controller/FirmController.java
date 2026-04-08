package com.example.Accuware.controller;

import com.example.Accuware.dto.FirmRequestDTO;
import com.example.Accuware.dto.FirmResponseDTO;
import com.example.Accuware.service.FirmService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// controller/FirmController.java
@RestController
@RequestMapping("/api/firms")
@RequiredArgsConstructor
public class FirmController {

    private final FirmService firmService;

    @PostMapping
    public ResponseEntity<FirmResponseDTO> add(
            @Valid @RequestBody FirmRequestDTO dto) {
        return ResponseEntity.ok(firmService.addFirm(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<FirmResponseDTO> update(
            @PathVariable Integer id,
            @Valid @RequestBody FirmRequestDTO dto) {
        return ResponseEntity.ok(firmService.updateFirm(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        firmService.deactivateFirm(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<FirmResponseDTO> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(firmService.getById(id));
    }

    @GetMapping
    public ResponseEntity<List<FirmResponseDTO>> getAll() {
        return ResponseEntity.ok(firmService.getAll());
    }

    @GetMapping("/search")
    public ResponseEntity<List<FirmResponseDTO>> search(@RequestParam String name) {
        return ResponseEntity.ok(firmService.searchByName(name));
    }
}
