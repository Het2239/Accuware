package com.example.Accuware.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name="payment_installment")
public class PaymentInstallment {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    @Column(name = "installment_id")
    private Integer installmentId;

    @ManyToOne
    @JoinColumn(name="payment_id",nullable=false)
    private Payment payment;

    @Column(nullable=false)
    private Integer installmentNo;

    @Column(nullable=false)
    private LocalDate dueDate;

    @Column(nullable=false,precision=12,scale=2)
    private BigDecimal expectedAmount;


    @Column(nullable=false)
    private String status = "pending";
}
