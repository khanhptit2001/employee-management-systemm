package com.example.employee_management.DTO.Request;

import com.example.employee_management.Enum.UserStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;
import java.util.UUID;

@Data
public class UserUpdateRequest {

    @Email(message = "EMAIL_INVALID")
    private String email;

    @Size(min = 5, max = 50, message = "USERNAME_INVALID")
    private String username;

    @Size(min = 8, message = "PASSWORD_INVALID") private String password;

    @Size(min = 5, max = 100, message = "FULLNAME_INVALID")
    private String fullName;

    @Pattern(regexp = "^\\d{10,11}$", message = "PHONE_INVALID")
    private String phone;

    private String avatar;

    private LocalDate birthday;
}