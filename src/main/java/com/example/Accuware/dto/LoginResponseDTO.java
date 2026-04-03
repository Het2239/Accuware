package com.example.Accuware.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

// dto/LoginResponseDTO.java
@Data
@AllArgsConstructor
public class LoginResponseDTO {
    private String token;
    private Integer staffId;
    private String username;
    private String name;
    private List<StaffFirmResponseDTO> firms;
}
