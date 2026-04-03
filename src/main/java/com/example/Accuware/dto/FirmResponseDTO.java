package com.example.Accuware.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

// dto/FirmResponseDTO.java
@Data
@AllArgsConstructor
public class FirmResponseDTO {
    private Integer firmId;
    private String name;
    private String gstin;
    private String pan;
    private String phone;
    private String email;
    private String address;
}
