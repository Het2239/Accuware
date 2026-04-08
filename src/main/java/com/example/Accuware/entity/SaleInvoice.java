package com.example.Accuware.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "sale_invoice")
public class SaleInvoice {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "invoice_id")
    private Long invoiceId;

    @OneToOne
    @JoinColumn(name="sale_id",nullable = false,unique = true)
    private Sale sale;

    @ManyToOne
    @JoinColumn(name = "payment_id",nullable=false)
    private Payment payment;

    @ManyToOne
    @JoinColumn(name="firm_id",nullable = false)
    private Firm firm;

    @ManyToOne
    @JoinColumn(name = "staff_id")
    private Staff staff;

    @Column(name = "invoice_number", unique = true)
    private String invoiceNumber;
}
