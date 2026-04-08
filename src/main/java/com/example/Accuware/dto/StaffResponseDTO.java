package com.example.Accuware.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;

// dto/StaffResponseDTO.java
@Data
@AllArgsConstructor
public class StaffResponseDTO {
    private Integer staffId;
    private String name;
    private String phone;
    private LocalDate dob;
    private String email;
    private String username;
    private String role;
    // password_hash intentionally excluded
}
