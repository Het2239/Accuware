package com.example.Accuware.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;

// dto/TransactionRequestDTO.java
@Data
public class TransactionRequestDTO {
    @NotNull
    private Integer paymentId;
    private Integer installmentId;
    private Integer fromMethodId;
    private Integer toMethodId;
    
    @NotNull 
    @Positive(message = "Transaction amount must be greater than zero")
    private BigDecimal amount;
    
    @NotNull 
    private String type;
    
    private String externalRef;
    private String note;
    private String particulars;
}
