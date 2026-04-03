package com.example.Accuware.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "firm")
public class Firm {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    @Column(name="firm_id")
    private Integer firmId;

    @Column(nullable=false)
    private String name;

    @Column(unique=true)
    private String gstin;

    @Column(unique=true)
    private String pan;

    private String phone;
    private String email;
    private String address;
}
