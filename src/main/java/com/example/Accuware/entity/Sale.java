package com.example.Accuware.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;

@Data
@Entity
@Table(name="sale")
public class Sale {
    @Id
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    @Column(name="sale_id")
    private Integer saleId;

    @ManyToOne
    @JoinColumn(name="cust_id",nullable = false)
    private Customer customer;

    @ManyToOne
    @JoinColumn(name="firm_id",nullable = false)
    private Firm firm;

    @ManyToOne
    @JoinColumn(name="staff_id")
    private Staff staff;

    @ManyToOne
    @JoinColumn(name="payment_id")
    private Payment payment;

    @Column(nullable = false)
    private LocalDate saleDate = LocalDate.now();
    @Column(name = "status", nullable = false)
    private String status = "active";
}
