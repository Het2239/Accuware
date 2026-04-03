package com.example.Accuware.repository;

import com.example.Accuware.entity.StockMovement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.security.core.parameters.P;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

// StockMovementRepository.java
@Repository
public interface StockMovementRepository extends JpaRepository<StockMovement, Integer> {
    @Query("select s from StockMovement s where s.inventory.inventoryId = :inventoryId")
    List<StockMovement> findByInventoryId(@Param("inventoryId") Integer inventoryId);

    @Query("select s from StockMovement s where s.staff.staffId = :staffId")
    List<StockMovement> findByStaffId(@Param("staffId") Integer staffId);
    List<StockMovement> findByMovementType(String movementType);
    List<StockMovement> findByReferenceIdAndReferenceType(Integer referenceId, String referenceType);
    List<StockMovement> findByMovementDateBetween(LocalDateTime from, LocalDateTime to);
}
