package com.example.Accuware.repository;

import com.example.Accuware.entity.Purchase;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import org.springframework.data.domain.Pageable;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

// PurchaseRepository.java
@Repository
public interface PurchaseRepository extends JpaRepository<Purchase, Integer> {

    @Query("SELECT p FROM Purchase p WHERE p.firm.firmId = :firmId")
    List<Purchase> findByFirmId(@Param("firmId") Integer firmId);

    @Query("SELECT p FROM Purchase p WHERE p.supplier.supplierId = :supplierId")
    List<Purchase> findBySupplierId(@Param("supplierId") Integer supplierId);

    @Query("SELECT p FROM Purchase p WHERE p.staff.staffId = :staffId")
    List<Purchase> findByStaffId(@Param("staffId") Integer staffId);

    List<Purchase> findByPurchaseDateBetween(LocalDate from, LocalDate to);

    @Query("SELECT p FROM Purchase p WHERE p.firm.firmId = :firmId " +
            "AND p.purchaseDate BETWEEN :from AND :to")
    List<Purchase> findByFirmAndDateRange(
            @Param("firmId") Integer firmId,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to
    );
    // PurchaseRepository.java
    @Query("SELECT p FROM Purchase p WHERE p.firm.firmId = :firmId AND p.status = 'active'")
    Page<Purchase> findActiveByFirmId(
            @Param("firmId") Integer firmId, Pageable pageable);

    @Query("SELECT p FROM Purchase p WHERE p.purchaseDate BETWEEN :from AND :to AND p.status = 'active'")
    Page<Purchase> findActiveByDateRange(
            @Param("from") LocalDate from,
            @Param("to") LocalDate to,
            Pageable pageable);

    @Query("SELECT p FROM Purchase p WHERE p.purchaseId = :purchaseId AND p.firm.firmId = :firmId")
    Optional<Purchase> findByIdAndFirmId(
        @Param("purchaseId") Integer purchaseId,
        @Param("firmId") Integer firmId
    );

    @Query("SELECT p FROM Purchase p WHERE p.firm.firmId = :firmId " +
           "AND p.purchaseDate BETWEEN :from AND :to AND p.status = 'active'")
    Page<Purchase> findActiveByFirmIdAndDateRange(
        @Param("firmId") Integer firmId,
        @Param("from") LocalDate from,
        @Param("to") LocalDate to,
        Pageable pageable
    );
}