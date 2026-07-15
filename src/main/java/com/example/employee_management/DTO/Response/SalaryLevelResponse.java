package com.example.employee_management.DTO.Response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SalaryLevelResponse {
    private UUID id;
    private String levelName;
    private BigDecimal hourlyRate;
    private BigDecimal baseSalary;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
