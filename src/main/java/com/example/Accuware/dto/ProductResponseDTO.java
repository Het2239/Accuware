package com.example.Accuware.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

// dto/ProductResponseDTO.java
@Data
@AllArgsConstructor
public class ProductResponseDTO {
    private Integer pid;
    private String name;
    private String brand;
    private String hsnCode;
    private String unit;
    private Integer catId;
    private String categoryName;
}