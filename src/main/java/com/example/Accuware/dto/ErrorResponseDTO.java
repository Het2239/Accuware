package com.example.Accuware.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

// dto/ErrorResponseDTO.java
@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponseDTO {
    private int status;
    private String message;
    private Map<String, String> errors;

    public ErrorResponseDTO(int status, String message) {
        this.status = status;
        this.message = message;
    }
}
