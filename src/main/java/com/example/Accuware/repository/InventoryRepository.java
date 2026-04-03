package com.example.Accuware.repository;

import com.example.Accuware.entity.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

// InventoryRepository.java
@Repository
public interface InventoryRepository extends JpaRepository<Inventory, Integer> {
    @Query("select i from Inventory i where i.batch.batchId =:batchId and i.firm.firmId=:firmId")
    Optional<Inventory> findByBatchIdAndFirmId(@Param("batchId") Integer batchId, @Param("firmId") Integer firmId);
    @Query("select i from Inventory i where i.firm.firmId = :firmId")
    List<Inventory> findByFirmId(@Param("firmId") Integer firmId);
    @Query("select i from Inventory i where i.batch.batchId = :batchId")
    List<Inventory> findByBatchId(@Param("batchId") Integer batchId);

    // low stock alert — qty below a given threshold
    @Query("SELECT i FROM Inventory i WHERE i.firm.firmId = :firmId " +
            "AND i.qtyAvailable <= :threshold")
    List<Inventory> findLowStock(
            @Param("firmId") Integer firmId,
            @Param("threshold") Integer threshold
    );

    // expired stock still sitting in inventory
    @Query("SELECT i FROM Inventory i WHERE i.batch.expiryDate < :today " +
            "AND i.qtyAvailable > 0")
    List<Inventory> findExpiredStock(@Param("today") LocalDate today);
}
