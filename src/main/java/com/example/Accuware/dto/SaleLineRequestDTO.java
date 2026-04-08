package com.example.Accuware.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;

// dto/SaleLineRequestDTO.java
@Data
public class SaleLineRequestDTO {
    @NotNull private Integer batchId;      // for sale we already know the batch
    @NotNull @Positive(message = "Quantity must be greater than zero")
    private Integer qty;
    @NotNull @Positive(message = "Unit price must be greater than zero")
    private BigDecimal unitPrice;
}
