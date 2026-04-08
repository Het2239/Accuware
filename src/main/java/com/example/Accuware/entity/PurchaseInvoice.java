package com.example.Accuware.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name="purchase_invoice")
public class PurchaseInvoice {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    @Column(name = "invoice_id")
    private Integer invoiceId;

    @OneToOne
    @JoinColumn(name="purchase_id",nullable=false,unique=true)
    private Purchase purchase;

    @ManyToOne
    @JoinColumn(name="payment_id",nullable=false)
    private Payment payment;

    @ManyToOne
    @JoinColumn(name="firm_id",nullable=false)
    private Firm firm;

    @ManyToOne
    @JoinColumn(name="staff_id")
    private Staff staff;

    @Column(name = "invoice_number", unique = true)
    private String invoiceNumber;
}
