package com.example.Accuware.entity;

import java.math.BigDecimal;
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
@Table(name="payment")
public class Payment {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    @Column(name = "payment_id")
    public Integer paymentId;

    @Column(nullable=false,precision=12,scale=2)
    private BigDecimal totalAmount;

    @Column(nullable=false,precision=12,scale=2)
    private BigDecimal amountPaid = BigDecimal.ZERO;

    @Column(nullable=false)
    private String status = "pending";

    @Column(nullable=false)
    private String paymentMode;
    @Column(name = "due_date")
    private LocalDate dueDate;

    private LocalDate issueDate = LocalDate.now();

    private String Description;

    @Column(nullable=false)
    private String payerType;

    @Column(nullable=false)
    private String payeeType;


}
