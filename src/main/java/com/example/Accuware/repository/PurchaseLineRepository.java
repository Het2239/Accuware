package com.example.Accuware.repository;

import com.example.Accuware.entity.PurchaseLine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

// PurchaseLineRepository.java
@Repository
public interface PurchaseLineRepository extends JpaRepository<PurchaseLine, Integer> {

    @Query("SELECT pl FROM PurchaseLine pl WHERE pl.purchase.purchaseId = :purchaseId")
    List<PurchaseLine> findByPurchaseId(@Param("purchaseId") Integer purchaseId);

    @Query("SELECT pl FROM PurchaseLine pl WHERE pl.batch.batchId = :batchId")
    List<PurchaseLine> findByBatchId(@Param("batchId") Integer batchId);
}
