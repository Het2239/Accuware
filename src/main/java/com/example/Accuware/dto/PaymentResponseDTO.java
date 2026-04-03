package com.example.Accuware.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

// dto/PaymentResponseDTO.java
@Data
@AllArgsConstructor
public class PaymentResponseDTO {
    private Integer paymentId;
    private BigDecimal totalAmount;
    private BigDecimal amountPaid;
    private String status;
    private String paymentMode;
    private LocalDate dueDate;
    private LocalDate issueDate;
    private String description;
    private String payerType;
    private String payeeType;
    private List<InstallmentResponseDTO> installments;
}
