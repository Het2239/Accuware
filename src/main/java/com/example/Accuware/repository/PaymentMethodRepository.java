package com.example.Accuware.repository;

import com.example.Accuware.entity.PaymentMethod;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

// PaymentMethodRepository.java
@Repository
public interface PaymentMethodRepository extends JpaRepository<PaymentMethod, Integer> {
    List<PaymentMethod> findByEntityTypeAndEntityId(String entityType, Integer entityId);
    List<PaymentMethod> findByEntityTypeAndEntityIdAndActive(
            String entityType, Integer entityId, Boolean isActive
    );
    List<PaymentMethod> findByMethodType(String methodType);
}
