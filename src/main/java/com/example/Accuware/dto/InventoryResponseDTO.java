package com.example.Accuware.dto;

import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Data;

// dto/InventoryResponseDTO.java
@Data
@AllArgsConstructor
public class InventoryResponseDTO {
    private Integer inventoryId;
    private Integer batchId;
    private String productName;
    private String brand;
    private LocalDate expiryDate;
    private BigDecimal mrp;
    private BigDecimal sellingPrice;
    private Integer firmId;
    private String firmName;
    private Integer qtyAvailable;
    private Integer qtyReserved;
    private LocalDateTime lastUpdated;
}
