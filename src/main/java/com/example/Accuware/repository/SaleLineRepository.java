package com.example.Accuware.repository;

import com.example.Accuware.entity.SaleLine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

// SaleLineRepository.java
@Repository
public interface SaleLineRepository extends JpaRepository<SaleLine, Integer> {

    @Query("SELECT sl FROM SaleLine sl WHERE sl.sale.saleId = :saleId")
    List<SaleLine> findBySaleId(@Param("saleId") Integer saleId);

    @Query("SELECT sl FROM SaleLine sl WHERE sl.batch.batchId = :batchId")
    List<SaleLine> findByBatchId(@Param("batchId") Integer batchId);
}
