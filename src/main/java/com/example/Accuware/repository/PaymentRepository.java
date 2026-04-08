package com.example.Accuware.repository;

import com.example.Accuware.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;
import java.util.Optional;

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

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Payment p WHERE p.paymentId = :paymentId")
    Optional<Payment> findByIdForUpdate(@Param("paymentId") Integer paymentId);

    @Query("SELECT p FROM Payment p " +
           "JOIN SaleInvoice si ON si.payment.paymentId = p.paymentId " +
           "WHERE si.firm.firmId = :firmId " +
           "AND p.dueDate < :date AND p.status != 'cancelled'")
    List<Payment> findOverdueByFirmId(
        @Param("firmId") Integer firmId,
        @Param("date") LocalDate date
    );

    @Query("SELECT p FROM Payment p " +
           "JOIN SaleInvoice si ON si.payment.paymentId = p.paymentId " +
           "WHERE si.firm.firmId = :firmId " +
           "AND p.totalAmount - p.amountPaid > 0 AND p.status != 'cancelled'")
    List<Payment> findOutstandingByFirmId(@Param("firmId") Integer firmId);

    @Query("SELECT p FROM Payment p " +
           "JOIN SaleInvoice si ON si.payment.paymentId = p.paymentId " +
           "WHERE si.firm.firmId = :firmId AND p.paymentId = :paymentId " +
           "UNION " +
           "SELECT p FROM Payment p " +
           "JOIN PurchaseInvoice pi ON pi.payment.paymentId = p.paymentId " +
           "WHERE pi.firm.firmId = :firmId AND p.paymentId = :paymentId")
    Optional<Payment> findByIdAndFirmId(
        @Param("paymentId") Integer paymentId,
        @Param("firmId") Integer firmId
    );
}