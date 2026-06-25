package com.example.employee_management.DTO.Request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AuthenticationRequest {
    @NotBlank(message = "USERNAME_NOT_NULL")
    private String email;

    @NotBlank(message = "PASSWORD_NOT_NULL")
    private String password;
}
