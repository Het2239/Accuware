package com.example.Accuware.repository;

import com.example.Accuware.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

// PaymentRepository.java
@Repository
public interface PaymentRepository extends JpaRepository<Payment, Integer> {

    List<Payment> findByStatus(String status);


    List<Payment> findByDueDateBefore(LocalDate date);          // overdue payments


    List<Payment> findByPaymentMode(String paymentMode);

    @Query("select p from Payment p where p.dueDate < :date")
    List<Payment> findOverduePayments(LocalDate date);

    @Query("SELECT p FROM Payment p WHERE p.totalAmount - p.amountPaid > 0 AND p.status != 'cancelled'")
    List<Payment> findAllWithOutstandingBalance();
}