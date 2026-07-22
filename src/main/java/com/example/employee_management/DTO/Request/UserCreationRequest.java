package com.example.employee_management.DTO.Request;

import com.example.employee_management.validation.annotation.StrongPassword;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserCreationRequest {
    @NotBlank(message = "PASSWORD_NOT_NULL")
    @StrongPassword(message = "PASSWORD_INVALID")
    private String password;

    @Email(message = "EMAIL_INVALID")
    @NotBlank(message = "EMAIL_NOT_NULL")
    private String email;

    @NotBlank(message = "ROLE_NOT_NULL")
    private String roleId;

    private String username;
}
