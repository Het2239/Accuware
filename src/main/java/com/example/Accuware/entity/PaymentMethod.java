package com.example.Accuware.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "payment_method")
public class PaymentMethod {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "method_id")
    private Integer methodId;

    @Column(nullable = false)
    private String entityType;      // firm / customer / supplier

    @Column(nullable = false)
    private Integer entityId;       // the actual id of that entity

    @Column(nullable = false)
    private String methodType;      // upi / bank_account / cash

    private String upiId;
    private String accountNo;
    private String ifscCode;
    private String bankName;
    private String accountHolder;

    @Column(nullable = false)
    private Boolean active = true;

    private String note;
}
