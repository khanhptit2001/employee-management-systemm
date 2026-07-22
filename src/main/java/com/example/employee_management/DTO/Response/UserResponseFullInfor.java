package com.example.employee_management.DTO.Response;

import java.io.Serializable;
import com.example.employee_management.Enum.UserStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.UUID;
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponseFullInfor implements Serializable {
    private UUID id;

    private String email;

    private String username;

    private String fullName;

    private String phone;

    private String avatar;

    private String position;

    private String level;

    private LocalDate birthday;

    private String salaryLevel;
}
