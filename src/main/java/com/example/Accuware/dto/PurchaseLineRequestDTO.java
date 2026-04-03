package com.example.Accuware.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

// dto/PurchaseLineRequestDTO.java
@Data
public class PurchaseLineRequestDTO {
    @NotNull private Integer pid;
    @NotNull private LocalDate expiryDate;
    @NotNull private BigDecimal mrp;
    private BigDecimal weight;
    @NotNull private BigDecimal purchasePrice;
    @NotNull private BigDecimal sellingPrice;
    @NotNull private Integer qty;
    @NotNull private BigDecimal unitPrice;
}
