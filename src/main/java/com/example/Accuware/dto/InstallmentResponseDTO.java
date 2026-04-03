package com.example.Accuware.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

// dto/InstallmentResponseDTO.java
@Data
@AllArgsConstructor
public class InstallmentResponseDTO {
    private Integer installmentId;
    private Integer installmentNo;
    private LocalDate dueDate;
    private BigDecimal expectedAmount;
    private String status;
}
