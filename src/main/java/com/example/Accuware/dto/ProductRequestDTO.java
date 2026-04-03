package com.example.Accuware.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

// dto/ProductRequestDTO.java
@Data
public class ProductRequestDTO {
    @NotBlank(message = "Product name is required")
    private String name;
    private String brand;
    private String hsnCode;
    @NotBlank(message = "Unit is required")
    private String unit;
    @NotNull(message = "Category is required")
    private Integer catId;
}
