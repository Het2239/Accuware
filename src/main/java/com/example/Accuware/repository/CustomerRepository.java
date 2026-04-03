package com.example.Accuware.repository;

import com.example.Accuware.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

// CustomerRepository.java
@Repository
public interface CustomerRepository extends JpaRepository<Customer, Integer> {
    List<Customer> findByNameContainingIgnoreCase(String name);
    Optional<Customer> findByPhone(String phone);
    Optional<Customer> findByGstin(String gstin);
}