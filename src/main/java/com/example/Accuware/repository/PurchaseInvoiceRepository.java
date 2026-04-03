package com.example.Accuware.repository;

import com.example.Accuware.entity.PurchaseInvoice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

// PurchaseInvoiceRepository.java
@Repository
public interface PurchaseInvoiceRepository extends JpaRepository<PurchaseInvoice, Integer> {
    @Query("select p from PurchaseInvoice p where p.purchase.purchaseId=:purchaseId")
    Optional<PurchaseInvoice> findByPurchaseId(Integer purchaseId);
    @Query("select p from PurchaseInvoice p where p.firm.firmId = :firmId")
    List<PurchaseInvoice> findByFirmId(Integer firmId);
    @Query("select p from PurchaseInvoice p where p.staff.staffId = :staffId")
    List<PurchaseInvoice> findByStaffId(Integer staffId);
}
