package com.example.Accuware.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

// dto/PaymentMethodResponseDTO.java
@Data
@AllArgsConstructor
public class PaymentMethodResponseDTO {
    private Integer methodId;
    private String entityType;
    private Integer entityId;
    private String methodType;
    private String upiId;
    private String accountNo;
    private String ifscCode;
    private String bankName;
    private String accountHolder;
    private Boolean active;
    private String note;
}
