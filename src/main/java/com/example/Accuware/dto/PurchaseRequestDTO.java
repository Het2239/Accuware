package com.example.Accuware.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

// dto/PurchaseRequestDTO.java
@Data
public class PurchaseRequestDTO {
    @NotNull private Integer supplierId;
    @NotNull private Integer firmId;
    @NotNull private Integer staffId;
    private LocalDate purchaseDate;
    @NotNull private List<PurchaseLineRequestDTO> lines;

    // optional — if null, payment is created later
    private PaymentRequestDTO payment;
}
