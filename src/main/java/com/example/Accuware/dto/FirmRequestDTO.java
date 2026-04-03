package com.example.Accuware.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

// dto/FirmRequestDTO.java
@Data
public class FirmRequestDTO {
    @NotBlank(message = "Firm name is required")
    private String name;
    private String gstin;
    private String pan;
    private String phone;
    private String email;
    private String address;
}
