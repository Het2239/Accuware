package com.example.Accuware.service;

import com.example.Accuware.dto.StaffFirmRequestDTO;
import com.example.Accuware.dto.StaffFirmResponseDTO;
import com.example.Accuware.dto.StaffRequestDTO;
import com.example.Accuware.dto.StaffResponseDTO;
import com.example.Accuware.entity.Staff;
import com.example.Accuware.entity.Firm;
import com.example.Accuware.entity.StaffFirm;
import com.example.Accuware.entity.StaffFirmId;
import com.example.Accuware.exception.ResourceNotFoundException;
import com.example.Accuware.exception.BusinessException;
import com.example.Accuware.exception.UnauthorizedAccessException;
import com.example.Accuware.repository.FirmRepository;
import com.example.Accuware.repository.StaffFirmRepository;
import com.example.Accuware.repository.StaffRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import com.example.Accuware.security.SecurityUtils;

// service/StaffService.java
@Service
@RequiredArgsConstructor
public class StaffService {

    private final StaffRepository staffRepository;
    private final FirmRepository firmRepository;
    private final StaffFirmRepository staffFirmRepository;
    private final PasswordEncoder passwordEncoder;   // Spring Security bean
    private final SecurityUtils securityUtils;

    public StaffResponseDTO addStaff(StaffRequestDTO dto) {
        if (staffRepository.findByUsername(dto.getUsername()).isPresent()) {
            throw new BusinessException("Username already taken: " + dto.getUsername());
        }
        Staff staff = new Staff();
        mapToEntity(dto, staff);
        return toResponse(staffRepository.save(staff));
    }

    public StaffResponseDTO updateStaff(Integer staffId, StaffRequestDTO dto) {
        Staff staff = staffRepository.findById(staffId)
                .orElseThrow(() -> new ResourceNotFoundException("Staff not found: " + staffId));
        mapToEntity(dto, staff);
        return toResponse(staffRepository.save(staff));
    }

    public void deactivateStaff(Integer staffId) {
        // revoke all firm access
        staffFirmRepository.findByStaffId(staffId)
                .forEach(sf -> {
                    sf.setActive(false);
                    staffFirmRepository.save(sf);
                });
    }

    public StaffResponseDTO getById(Integer staffId) {
        return staffRepository.findById(staffId)
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Staff not found: " + staffId));
    }

    public List<StaffResponseDTO> searchByName(String name) {
        return staffRepository.findByNameContainingIgnoreCase(name)
                .stream().map(this::toResponse).toList();
    }

    public List<StaffResponseDTO> getAll() {
        return staffRepository.findAll()
                .stream().map(this::toResponse).toList();
    }

    // StaffFirm operations
    public StaffFirmResponseDTO addAccess(StaffFirmRequestDTO dto) {
        Staff staff = staffRepository.findById(dto.getStaffId())
                .orElseThrow(() -> new ResourceNotFoundException("Staff not found"));
        Firm firm = firmRepository.findById(dto.getFirmId())
                .orElseThrow(() -> new ResourceNotFoundException("Firm not found"));

        StaffFirmId id = new StaffFirmId();
        id.setStaffId(dto.getStaffId());
        id.setFirmId(dto.getFirmId());

        if (staffFirmRepository.findById(id).isPresent()) {
            throw new BusinessException("Access already exists for this staff-firm pair");
        }

        StaffFirm sf = new StaffFirm();
        sf.setId(id);
        sf.setStaff(staff);
        sf.setFirm(firm);
        sf.setPosition(dto.getPosition());
        sf.setJoinedDate(dto.getJoinedDate());
        sf.setActive(true);
        return toFirmResponse(staffFirmRepository.save(sf));
    }

    public StaffFirmResponseDTO revokeAccess(Integer staffId, Integer firmId) {
        StaffFirm sf = staffFirmRepository.findByStaffIdAndFirmId(staffId, firmId)
                .orElseThrow(() -> new ResourceNotFoundException("Access record not found"));
        sf.setActive(false);
        return toFirmResponse(staffFirmRepository.save(sf));
    }

    public StaffFirmResponseDTO reactivateAccess(Integer staffId, Integer firmId) {
        StaffFirm sf = staffFirmRepository.findByStaffIdAndFirmId(staffId, firmId)
                .orElseThrow(() -> new ResourceNotFoundException("Access record not found"));
        sf.setActive(true);
        return toFirmResponse(staffFirmRepository.save(sf));
    }

    public StaffFirmResponseDTO updatePosition(Integer staffId, Integer firmId, String position) {
        StaffFirm sf = staffFirmRepository.findByStaffIdAndFirmId(staffId, firmId)
                .orElseThrow(() -> new ResourceNotFoundException("Access record not found"));
        sf.setPosition(position);
        return toFirmResponse(staffFirmRepository.save(sf));
    }

    public List<StaffFirmResponseDTO> getFirmsForStaff(Integer staffId) {
        return staffFirmRepository.findByStaffId(staffId)
                .stream().map(this::toFirmResponse).toList();
    }

    public List<StaffFirmResponseDTO> getStaffForFirm(Integer firmId) {
        return staffFirmRepository.findByFirmId(firmId)
                .stream().map(this::toFirmResponse).toList();
    }

    private void mapToEntity(StaffRequestDTO dto, Staff staff) {
        staff.setName(dto.getName());
        staff.setPhone(dto.getPhone());
        staff.setDob(dto.getDob());
        staff.setEmail(dto.getEmail());
        staff.setUsername(dto.getUsername());
        staff.setPasswordHash(passwordEncoder.encode(dto.getPassword()));
        staff.setRole(dto.getRole() != null ? dto.getRole() : "STAFF");
    }

    private StaffResponseDTO toResponse(Staff s) {
        return new StaffResponseDTO(
                s.getStaffId(), s.getName(), s.getPhone(),
                s.getDob(), s.getEmail(), s.getUsername(), s.getRole()
        );
    }

    private StaffFirmResponseDTO toFirmResponse(StaffFirm sf) {
        return new StaffFirmResponseDTO(
                sf.getId().getStaffId(), sf.getStaff().getName(),
                sf.getId().getFirmId(), sf.getFirm().getName(),
                sf.getPosition(), sf.getJoinedDate(), sf.getActive()
        );
    }
    public void verifyStaffBelongsToFirm(Integer staffId, Integer firmId) {
        StaffFirm sf = staffFirmRepository.findByStaffIdAndFirmId(staffId, firmId)
                .orElseThrow(() -> new UnauthorizedAccessException(
                        "Staff does not have access to this firm"));
        if (!sf.getActive()) {
            throw new UnauthorizedAccessException(
                    "Staff access to this firm has been revoked");
        }
    }

    public Staff verifyAndGetCurrentStaff(Integer firmId) {
        Staff staff = securityUtils.getCurrentStaff();
        StaffFirm sf = staffFirmRepository
            .findByStaffIdAndFirmId(staff.getStaffId(), firmId)
            .orElseThrow(() -> new UnauthorizedAccessException(
                "You do not have access to firm: " + firmId));
        if (!sf.getActive()) {
            throw new UnauthorizedAccessException(
                "Your access to this firm has been revoked");
        }
        return staff;
    }
}
