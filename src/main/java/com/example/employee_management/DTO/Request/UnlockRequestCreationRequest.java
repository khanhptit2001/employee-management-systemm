package com.example.employee_management.DTO.Request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UnlockRequestCreationRequest {
    private UUID employeeId;

    @NotNull
    LocalDate startDate;

    @NotNull
    LocalDate endDate;

    @NotBlank(message = "Lý do mở khóa không được để trống")
    @Size(min = 5, max = 500, message = "Lý do mở khóa phải từ 5 đến 500 ký tự")
    private String reason;
}

