package com.example.Accuware.repository;

import com.example.Accuware.entity.Batch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

// BatchRepository.java
@Repository
public interface BatchRepository extends JpaRepository<Batch, Integer> {
    @Query("select b from Batch b where b.product.pid = :pid")
    List<Batch> findByProductPid(Integer pid);

    @Query("select b from Batch b where b.expiryDate <= :date")
    List<Batch> findByExpiryDateBefore(LocalDate date);         // expired batches

    @Query("select  b from Batch b where b.expiryDate > :date")
    List<Batch> findByExpiryDateAfter(LocalDate date);          // active batches
}
