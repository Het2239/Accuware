package com.example.Accuware.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

// dto/SaleResponseDTO.java
@Data
@AllArgsConstructor
public class SaleResponseDTO {
    private Integer saleId;
    private Integer custId;
    private String customerName;
    private Integer firmId;
    private String firmName;
    private Integer staffId;
    private String staffName;
    private LocalDate saleDate;
    private List<SaleLineResponseDTO> lines;
    private PaymentResponseDTO payment;     // null if not created yet
    private Integer invoiceId;
}
