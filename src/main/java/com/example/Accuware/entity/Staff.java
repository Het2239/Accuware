package com.example.Accuware.entity;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name="staff")
public class Staff {
    
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    @Column(name = "staff_id")
    private Integer staffId;

    @Column(nullable=false)
    private String name;

    private String phone;
    private LocalDate dob;
    
    @Column(unique=true)
    private String email;

    @Column(nullable=false,unique=true)
    private String username;

    @Column(name="password_hash",nullable=false)
    private String passwordHash;

    @Column(name = "role", nullable = false)
    private String role = "STAFF";  // ADMIN or STAFF
}
