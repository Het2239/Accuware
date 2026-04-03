package com.example.Accuware.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

// dto/SupplierRequestDTO.java
@Data
public class SupplierRequestDTO {
    @NotBlank(message = "Name is required")
    private String name;
    private String phone;
    private String email;
    private String address;
    private String gstin;
}
