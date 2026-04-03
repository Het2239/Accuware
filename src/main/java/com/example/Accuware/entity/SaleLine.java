package com.example.Accuware.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Entity
@Table(name = "sale_line")
public class SaleLine {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "line_id")
    private Integer lineId;

    @ManyToOne
    @JoinColumn(name="sale_id",nullable = false)
    private Sale sale;

    @ManyToOne
    @JoinColumn(name="batch_id",nullable = false)
    private Batch batch;

    @Column(nullable = false)
    private Integer qty;

    @Column(nullable = false,precision = 10,scale = 2)
    private BigDecimal unitPrice;
}
