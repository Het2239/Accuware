package com.example.Accuware.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

// dto/InstallmentRequestDTO.java
@Data
public class InstallmentRequestDTO {
    @NotNull private Integer installmentNo;
    @NotNull private LocalDate dueDate;
    @NotNull private BigDecimal expectedAmount;
}
