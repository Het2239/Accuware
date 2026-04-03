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
import jakarta.persistence.UniqueConstraint;
import lombok.Data;

@Data
@Entity
@Table(name = "batch",uniqueConstraints=@UniqueConstraint(columnNames = {"pid","expiry_date","mrp","purchase_price","selling_price"}))
public class Batch {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="batch_id")
    private Integer batchId;

    @ManyToOne
    @JoinColumn(name = "pid", nullable = false)
    private Product product;

    @Column( nullable = false)
    private LocalDate expiryDate;

    @Column(nullable = false,precision=10, scale=2)
    private BigDecimal mrp;

    @Column(precision=10, scale=3)
    private BigDecimal weight;

    @Column(nullable = false,precision=10, scale=2)
    private BigDecimal purchasePrice;

    @Column(nullable = false,precision=10, scale=2)
    private BigDecimal sellingPrice;
}
