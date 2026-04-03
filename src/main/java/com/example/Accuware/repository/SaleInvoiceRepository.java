package com.example.Accuware.repository;

import com.example.Accuware.entity.SaleInvoice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

// SaleInvoiceRepository.java
@Repository
public interface SaleInvoiceRepository extends JpaRepository<SaleInvoice, Integer> {
    @Query("select i from SaleInvoice i where i.sale.saleId = :saleId")
    Optional<SaleInvoice> findBySaleId(@Param("saleId") Integer saleId);

    @Query("select i from SaleInvoice i where i.firm.firmId = :firmId")
    List<SaleInvoice> findByFirmId(@Param("firmId") Integer firmId);

    @Query("select i from SaleInvoice i where i.staff.staffId = :staffId")
    List<SaleInvoice> findByStaffId(@Param("staffId") Integer staffId);
}
