package com.example.Accuware.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

// dto/TransactionResponseDTO.java
@Data
@AllArgsConstructor
public class TransactionResponseDTO {
    private Integer txnId;
    private Integer paymentId;
    private Integer installmentId;
    private Integer staffId;
    private String staffName;
    private Integer fromMethodId;
    private Integer toMethodId;
    private LocalDate txnDate;
    private BigDecimal amount;
    private String type;
    private String externalRef;
    private String note;
    private String particulars;
}
