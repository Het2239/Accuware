package com.example.Accuware.repository;

import com.example.Accuware.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

// TransactionRepository.java
@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Integer> {
    @Query("select t from Transaction t where t.payment.paymentId = :paymentId")
    List<Transaction> findByPaymentId(@Param("paymentId") Integer paymentId);

    @Query("select t from Transaction t where t.installment.installmentId = :installmentId")
    List<Transaction> findByInstallmentId(@Param("installmentId") Integer installmentId);

    @Query("select t from Transaction t where t.staff.staffId = :staffId")
    List<Transaction> findByStaffId(@Param("staffId") Integer staffId);
    List<Transaction> findByTxnDateBetween(LocalDate from, LocalDate to);
    List<Transaction> findByType(String type);
}
