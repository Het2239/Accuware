package com.example.Accuware.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

// dto/SupplierResponseDTO.java
@Data
@AllArgsConstructor
public class SupplierResponseDTO {
    private Integer supplierId;
    private String name;
    private String phone;
    private String email;
    private String address;
    private String gstin;
}
