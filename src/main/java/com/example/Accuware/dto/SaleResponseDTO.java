package com.example.Accuware.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SaleResponseDTO {
    private Integer saleId;
    private Integer custId;
    private String customerName;
    private Integer firmId;
    private String firmName;
    private Integer staffId;
    private String staffName;
    private LocalDate saleDate;
    private String status;
    private List<SaleLineResponseDTO> lines;
    private PaymentResponseDTO payment;
    private Integer invoiceId;
    private String invoiceNumber;
}
