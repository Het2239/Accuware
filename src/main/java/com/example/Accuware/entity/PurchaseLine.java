package com.example.Accuware.entity;

import java.math.BigDecimal;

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
@Table(name="purchase_line")
public class PurchaseLine {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    @Column(name = "line_id")
    private Integer lineId;

    @ManyToOne
    @JoinColumn(name="purchase_id",nullable=false)
    private Purchase purchase;

    @ManyToOne
    @JoinColumn(name="batch_id",nullable=false)
    private Batch batch;

    @Column(nullable=false)
    private Integer qty;

    @Column(nullable=false,precision=10,scale=2)
    private BigDecimal unitPrice;
}


