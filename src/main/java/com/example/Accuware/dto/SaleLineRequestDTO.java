package com.example.Accuware.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

// dto/SaleLineRequestDTO.java
@Data
public class SaleLineRequestDTO {
    @NotNull private Integer batchId;      // for sale we already know the batch
    @NotNull private Integer qty;
    @NotNull private BigDecimal unitPrice;
}
