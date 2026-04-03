package com.example.Accuware.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

// dto/LoginRequestDTO.java
@Data
public class LoginRequestDTO {
    @NotBlank private String username;
    @NotBlank private String password;
}
