package com.example.Accuware.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDate;

// dto/StaffRequestDTO.java
@Data
public class StaffRequestDTO {
    @NotBlank(message = "Name is required")
    private String name;
    private String phone;
    private LocalDate dob;
    private String email;
    @NotBlank(message = "Username is required")
    private String username;
    @NotBlank(message = "Password is required")
    private String password;         // plain text in — gets hashed in service
    private String role = "STAFF";  // defaults to STAFF, admin sets ADMIN
}
