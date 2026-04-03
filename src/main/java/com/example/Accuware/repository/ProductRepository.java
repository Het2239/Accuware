package com.example.Accuware.repository;

import com.example.Accuware.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

// ProductRepository.java
@Repository
public interface ProductRepository extends JpaRepository<Product, Integer> {

    List<Product> findByNameContainingIgnoreCase(String name);
    List<Product> findByBrandContainingIgnoreCase(String brand);
    List<Product> findByHsnCode(String hsnCode);

    @Query("SELECT p FROM Product p WHERE p.category.catId = :catId")
    List<Product> findByCategoryId(@Param("catId") Integer catId);
}