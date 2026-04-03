package com.example.Accuware.entity;

import jakarta.annotation.Generated;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name="customer")
public class Customer {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    @Column(name = "cust_id")
    private Integer custId;

    @Column(nullable=false)
    private String name;

    @Column(length=15)
    private String phone;

    @Column(length=100)
    private String email;

    private String address;

    @Column(length=15)
    private String gstin;
}
