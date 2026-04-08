package com.example.Accuware.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

// dto/PurchaseLineRequestDTO.java
@Data
public class PurchaseLineRequestDTO {
    @NotNull private Integer pid;
    @NotNull private LocalDate expiryDate;
    @NotNull @Positive(message = "MRP must be greater than zero")
    private BigDecimal mrp;
    @Positive(message = "Weight must be greater than zero")
    private BigDecimal weight;
    @NotNull @Positive(message = "Purchase price must be greater than zero")
    private BigDecimal purchasePrice;
    @NotNull @Positive(message = "Selling price must be greater than zero")
    private BigDecimal sellingPrice;
    @NotNull @Positive(message = "Quantity must be greater than zero")
    private Integer qty;
    @NotNull @Positive(message = "Unit price must be greater than zero")
    private BigDecimal unitPrice;
}
