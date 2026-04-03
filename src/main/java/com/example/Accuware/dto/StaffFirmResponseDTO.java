package com.example.Accuware.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;

// dto/StaffFirmResponseDTO.java
@Data
@AllArgsConstructor
public class StaffFirmResponseDTO {
    private Integer staffId;
    private String staffName;
    private Integer firmId;
    private String firmName;
    private String position;
    private LocalDate joinedDate;
    private Boolean active;
}
