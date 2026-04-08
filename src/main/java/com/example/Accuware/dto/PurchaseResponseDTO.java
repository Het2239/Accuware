package com.example.Accuware.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PurchaseResponseDTO {
    private Integer purchaseId;
    private Integer supplierId;
    private String supplierName;
    private Integer firmId;
    private String firmName;
    private Integer staffId;
    private String staffName;
    private LocalDate purchaseDate;
    private String status;
    private List<PurchaseLineResponseDTO> lines;
    private PaymentResponseDTO payment;
    private Integer invoiceId;
    private String invoiceNumber;
}
