package com.example.Accuware.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

// dto/CustomerResponseDTO.java
@Data
@AllArgsConstructor
public class CustomerResponseDTO {
    private Integer custId;
    private String name;
    private String phone;
    private String email;
    private String address;
    private String gstin;
}
