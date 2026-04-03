package com.example.Accuware.repository;

import com.example.Accuware.entity.PaymentInstallment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

// PaymentInstallmentRepository.java
@Repository
public interface PaymentInstallmentRepository extends JpaRepository<PaymentInstallment, Integer> {
    @Query("select pi from PaymentInstallment pi where pi.payment.paymentId=:paymentId")
    List<PaymentInstallment> findByPaymentId(Integer paymentId);
    List<PaymentInstallment> findByStatus(String status);
    List<PaymentInstallment> findByDueDateBeforeAndStatus(LocalDate date, String status); // overdue
}
