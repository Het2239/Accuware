package com.example.Accuware.controller;

import com.example.Accuware.dto.StaffFirmRequestDTO;
import com.example.Accuware.dto.StaffFirmResponseDTO;
import com.example.Accuware.dto.StaffRequestDTO;
import com.example.Accuware.dto.StaffResponseDTO;
import com.example.Accuware.service.StaffService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// controller/StaffController.java
@RestController
@RequestMapping("/api/staff")
@RequiredArgsConstructor
public class StaffController {

    private final StaffService staffService;

    @PostMapping
    public ResponseEntity<StaffResponseDTO> add(
            @Valid @RequestBody StaffRequestDTO dto) {
        return ResponseEntity.ok(staffService.addStaff(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<StaffResponseDTO> update(
            @PathVariable Integer id,
            @Valid @RequestBody StaffRequestDTO dto) {
        return ResponseEntity.ok(staffService.updateStaff(id, dto));
    }

    @PutMapping("/{id}/deactivate")
    public ResponseEntity<Void> deactivate(@PathVariable Integer id) {
        staffService.deactivateStaff(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<StaffResponseDTO> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(staffService.getById(id));
    }

    @GetMapping
    public ResponseEntity<List<StaffResponseDTO>> getAll() {
        return ResponseEntity.ok(staffService.getAll());
    }

    @GetMapping("/search")
    public ResponseEntity<List<StaffResponseDTO>> search(@RequestParam String name) {
        return ResponseEntity.ok(staffService.searchByName(name));
    }

    // StaffFirm endpoints
    @PostMapping("/access")
    public ResponseEntity<StaffFirmResponseDTO> addAccess(
            @Valid @RequestBody StaffFirmRequestDTO dto) {
        return ResponseEntity.ok(staffService.addAccess(dto));
    }

    @PutMapping("/{staffId}/access/{firmId}/revoke")
    public ResponseEntity<StaffFirmResponseDTO> revokeAccess(
            @PathVariable Integer staffId,
            @PathVariable Integer firmId) {
        return ResponseEntity.ok(staffService.revokeAccess(staffId, firmId));
    }

    @PutMapping("/{staffId}/access/{firmId}/reactivate")
    public ResponseEntity<StaffFirmResponseDTO> reactivateAccess(
            @PathVariable Integer staffId,
            @PathVariable Integer firmId) {
        return ResponseEntity.ok(staffService.reactivateAccess(staffId, firmId));
    }

    @PutMapping("/{staffId}/access/{firmId}/position")
    public ResponseEntity<StaffFirmResponseDTO> updatePosition(
            @PathVariable Integer staffId,
            @PathVariable Integer firmId,
            @RequestParam String position) {
        return ResponseEntity.ok(staffService.updatePosition(staffId, firmId, position));
    }

    @GetMapping("/{staffId}/firms")
    public ResponseEntity<List<StaffFirmResponseDTO>> getFirmsForStaff(
            @PathVariable Integer staffId) {
        return ResponseEntity.ok(staffService.getFirmsForStaff(staffId));
    }

    @GetMapping("/firm/{firmId}")
    public ResponseEntity<List<StaffFirmResponseDTO>> getStaffForFirm(
            @PathVariable Integer firmId) {
        return ResponseEntity.ok(staffService.getStaffForFirm(firmId));
    }
}
