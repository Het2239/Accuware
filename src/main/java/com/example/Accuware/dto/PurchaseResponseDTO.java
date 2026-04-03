package com.example.Accuware.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

// dto/PurchaseResponseDTO.java
@Data
@AllArgsConstructor
public class PurchaseResponseDTO {
    private Integer purchaseId;
    private Integer supplierId;
    private String supplierName;
    private Integer firmId;
    private String firmName;
    private Integer staffId;
    private String staffName;
    private LocalDate purchaseDate;
    private List<PurchaseLineResponseDTO> lines;
    private PaymentResponseDTO payment;     // null if not created yet
    private Integer invoiceId;
}
