package com.example.Accuware.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

// dto/StockMovementResponseDTO.java
@Data
@AllArgsConstructor
public class StockMovementResponseDTO {
    private Integer movementId;
    private Integer inventoryId;
    private Integer staffId;
    private String staffName;
    private LocalDateTime movementDate;
    private Integer qty;
    private String movementType;
    private Integer referenceId;
    private String referenceType;
    private String note;
}
