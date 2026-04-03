package com.example.Accuware.repository;

import com.example.Accuware.entity.Staff;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

// StaffRepository.java
@Repository
public interface StaffRepository extends JpaRepository<Staff, Integer> {
    @Query("SELECT s from Staff s where s.username = :username")
    Optional<Staff> findByUsername(String username);

    @Query("SELECT s FROM Staff s WHERE s.email = :email")
    Optional<Staff> findByEmail(String email);

    @Query("SELECT s FROM Staff s WHERE s.name = :name")
    List<Staff> findByNameContainingIgnoreCase(String name);
}