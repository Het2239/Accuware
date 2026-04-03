package com.example.Accuware.repository;

import com.example.Accuware.entity.Firm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

// FirmRepository.java
@Repository
public interface FirmRepository extends JpaRepository<Firm, Integer> {
    Optional<Firm> findByGstin(String gstin);
    List<Firm> findByNameContainingIgnoreCase(String name);
}