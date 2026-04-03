package com.example.Accuware.repository;

import com.example.Accuware.entity.Purchase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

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
}