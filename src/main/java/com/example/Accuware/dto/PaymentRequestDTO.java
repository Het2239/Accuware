package com.example.Accuware.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

// dto/PaymentRequestDTO.java
@Data
public class PaymentRequestDTO {
    @NotNull
    private BigDecimal totalAmount;
    @NotNull
    private String paymentMode;        // full / installment
    private LocalDate dueDate;
    private String description;
    @NotNull
    private String payerType;          // customer / firm
    @NotNull
    private String payeeType;          // supplier / firm

    // optional installments — only if paymentMode = installment
    private List<InstallmentRequestDTO> installments;
}
