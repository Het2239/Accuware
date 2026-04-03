package com.example.Accuware.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "transaction")
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "txn_id")
    private Integer txnId;

    @ManyToOne
    @JoinColumn(name = "payment_id", nullable = false)
    private Payment payment;

    @ManyToOne
    @JoinColumn(name = "installment_id")
    private PaymentInstallment installment;

    @ManyToOne
    @JoinColumn(name = "staff_id")
    private Staff staff;

    @ManyToOne
    @JoinColumn(name = "from_method_id")
    private PaymentMethod fromMethod;

    @ManyToOne
    @JoinColumn(name = "to_method_id")
    private PaymentMethod toMethod;

    @Column(name = "txn_date", nullable = false)
    private LocalDate txnDate = LocalDate.now();

    @Column(name = "amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(name = "type", nullable = false)
    private String type;

    @Column(name = "external_ref")
    private String externalRef;

    @Column(name = "note")
    private String note;

    @Column(name = "particulars")
    private String particulars;
}