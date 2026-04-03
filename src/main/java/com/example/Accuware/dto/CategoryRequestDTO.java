package com.example.Accuware.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;
// dto/CategoryRequestDTO.java
@Data
public class CategoryRequestDTO {
    @NotBlank(message = "Category name is required")
    private String name;
}
