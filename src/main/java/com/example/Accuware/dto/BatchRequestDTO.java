package com.example.Accuware.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

// dto/BatchRequestDTO.java
@Data
public class BatchRequestDTO {
    @NotNull(message = "Product ID is required")
    private Integer pid;
    @NotNull(message = "Expiry date is required")
    private LocalDate expiryDate;
    @NotNull(message = "MRP is required")
    private BigDecimal mrp;
    private BigDecimal weight;
    @NotNull(message = "Purchase price is required")
    private BigDecimal purchasePrice;
    @NotNull(message = "Selling price is required")
    private BigDecimal sellingPrice;
}
