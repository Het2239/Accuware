package com.example.Accuware.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

// dto/SaleRequestDTO.java
@Data
public class SaleRequestDTO {
    @NotNull private Integer custId;
    @NotNull private Integer firmId;
    @NotNull private Integer staffId;
    private LocalDate saleDate;
    @NotNull private List<SaleLineRequestDTO> lines;

    // optional — if null, payment is created later
    private PaymentRequestDTO payment;
}
