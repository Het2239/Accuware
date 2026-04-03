package com.example.Accuware.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

// dto/PurchaseLineResponseDTO.java
@Data
@AllArgsConstructor
public class PurchaseLineResponseDTO {
    private Integer lineId;
    private Integer batchId;
    private String productName;
    private String brand;
    private Integer qty;
    private BigDecimal unitPrice;
}
