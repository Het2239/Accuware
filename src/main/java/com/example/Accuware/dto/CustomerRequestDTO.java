package com.example.Accuware.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

// dto/CustomerRequestDTO.java
@Data
public class CustomerRequestDTO {
    @NotBlank(message = "Name is required")
    private String name;
    private String phone;
    private String email;
    private String address;
    private String gstin;
}
