package com.example.Accuware.service;

import com.example.Accuware.dto.LoginRequestDTO;
import com.example.Accuware.dto.LoginResponseDTO;
import com.example.Accuware.dto.StaffFirmResponseDTO;
import com.example.Accuware.entity.Staff;
import com.example.Accuware.repository.StaffFirmRepository;
import com.example.Accuware.repository.StaffRepository;
import com.example.Accuware.security.JwtUtil;
import com.example.Accuware.exception.UnauthorizedAccessException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

// service/AuthService.java
@Service
@RequiredArgsConstructor
public class AuthService {

    private final StaffRepository staffRepository;
    private final StaffFirmRepository staffFirmRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public LoginResponseDTO login(LoginRequestDTO dto) {
        Staff staff = staffRepository.findByUsername(dto.getUsername())
                .orElseThrow(() -> new UnauthorizedAccessException("Invalid username or password"));

        if (!passwordEncoder.matches(dto.getPassword(), staff.getPasswordHash())) {
            throw new UnauthorizedAccessException("Invalid username or password");
        }

        String token = jwtUtil.generateToken(
                staff.getUsername(), staff.getStaffId()
        );

        List<StaffFirmResponseDTO> firms = staffFirmRepository
                .findByStaffId(staff.getStaffId())
                .stream()
                .filter(sf -> sf.getActive())
                .map(sf -> new StaffFirmResponseDTO(
                        sf.getId().getStaffId(),
                        sf.getStaff().getName(),
                        sf.getId().getFirmId(),
                        sf.getFirm().getName(),
                        sf.getPosition(),
                        sf.getJoinedDate(),
                        sf.getActive()
                )).toList();

        return new LoginResponseDTO(
                token,
                staff.getStaffId(),
                staff.getUsername(),
                staff.getName(),
                firms
        );
    }
}
