package com.example.Accuware.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

// dto/StaffFirmRequestDTO.java
@Data
public class StaffFirmRequestDTO {
    @NotNull private Integer staffId;
    @NotNull private Integer firmId;
    @NotBlank private String position;
    @NotNull private LocalDate joinedDate;
}
