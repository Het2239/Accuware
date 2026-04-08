package com.example.Accuware.repository;

import com.example.Accuware.entity.Sale;

import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import org.springframework.data.domain.Pageable;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

// SaleRepository.java
@Repository
public interface SaleRepository extends JpaRepository<Sale, Integer> {

    @Query("SELECT s FROM Sale s WHERE s.firm.firmId = :firmId")
    List<Sale> findByFirmId(@Param("firmId") Integer firmId);

    @Query("SELECT s FROM Sale s WHERE s.customer.custId = :custId")
    List<Sale> findByCustomerId(@Param("custId") Integer custId);

    @Query("SELECT s FROM Sale s WHERE s.staff.staffId = :staffId")
    List<Sale> findByStaffId(@Param("staffId") Integer staffId);

    List<Sale> findBySaleDateBetween(LocalDate from, LocalDate to);

    @Query("SELECT s FROM Sale s WHERE s.firm.firmId = :firmId " +
            "AND s.saleDate BETWEEN :from AND :to")
    List<Sale> findByFirmAndDateRange(
            @Param("firmId") Integer firmId,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to
    );
    // SaleRepository.java
    @Query("SELECT s FROM Sale s WHERE s.firm.firmId = :firmId AND s.status = 'active'")
    Page<Sale> findActiveByFirmId(
            @Param("firmId") Integer firmId, Pageable pageable);

    @Query("SELECT s FROM Sale s WHERE s.saleDate BETWEEN :from AND :to AND s.status = 'active'")
    Page<Sale> findActiveByDateRange(
            @Param("from") LocalDate from,
            @Param("to") LocalDate to,
            Pageable pageable);

    @Query("SELECT s FROM Sale s WHERE s.saleId = :saleId AND s.firm.firmId = :firmId")
    Optional<Sale> findByIdAndFirmId(
        @Param("saleId") Integer saleId,
        @Param("firmId") Integer firmId
    );

    @Query("SELECT s FROM Sale s WHERE s.firm.firmId = :firmId " +
           "AND s.saleDate BETWEEN :from AND :to AND s.status = 'active'")
    Page<Sale> findActiveByFirmIdAndDateRange(
        @Param("firmId") Integer firmId,
        @Param("from") LocalDate from,
        @Param("to") LocalDate to,
        Pageable pageable
    );
}
