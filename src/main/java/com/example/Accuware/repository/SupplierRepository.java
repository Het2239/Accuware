package com.example.Accuware.repository;

import com.example.Accuware.entity.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

// SupplierRepository.java
@Repository
public interface SupplierRepository extends JpaRepository<Supplier, Integer> {
    List<Supplier> findByNameContainingIgnoreCase(String name);
    Optional<Supplier> findByPhone(String phone);
    Optional<Supplier> findByGstin(String gstin);
}