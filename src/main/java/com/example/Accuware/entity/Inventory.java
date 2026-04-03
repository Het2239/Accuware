package com.example.Accuware.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "inventory",uniqueConstraints = @UniqueConstraint(columnNames = {"batch_id","firm_id"}))
public class Inventory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "inventory_id")
    private Integer inventoryId;

    @ManyToOne
    @JoinColumn(name = "batch_id",nullable = false)
    private Batch batch;

    @ManyToOne
    @JoinColumn(name = "firm_id", nullable = false)
    private Firm firm;

    @Column(nullable = false)
    private Integer qtyAvailable=0;


    @Column(nullable = false)
    private Integer qtyReserved=0;

    @Column(nullable = false)
    private LocalDateTime lastUpdated = LocalDateTime.now();

}
