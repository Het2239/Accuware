package com.example.Accuware.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

// dto/SaleLineResponseDTO.java
@Data
@AllArgsConstructor
public class SaleLineResponseDTO {
    private Integer lineId;
    private Integer batchId;
    private String productName;
    private String brand;
    private Integer qty;
    private BigDecimal unitPrice;
}
