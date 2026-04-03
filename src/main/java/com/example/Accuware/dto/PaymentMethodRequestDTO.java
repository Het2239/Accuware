package com.example.Accuware.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

// dto/PaymentMethodRequestDTO.java
@Data
public class PaymentMethodRequestDTO {
    @NotBlank private String entityType;
    @NotNull private Integer entityId;
    @NotBlank private String methodType;
    private String upiId;
    private String accountNo;
    private String ifscCode;
    private String bankName;
    private String accountHolder;
    private String note;
}
