package com.example.Accuware.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

// dto/BatchResponseDTO.java
@Data
@AllArgsConstructor
public class BatchResponseDTO {
    private Integer batchId;
    private Integer pid;
    private String productName;
    private String brand;
    private LocalDate expiryDate;
    private BigDecimal mrp;
    private BigDecimal weight;
    private BigDecimal purchasePrice;
    private BigDecimal sellingPrice;
}
