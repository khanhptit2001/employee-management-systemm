package com.example.employee_management.DTO.Request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SalaryLevelRequest {
    @NotBlank
    @Size(max = 100)
    private String levelName;

    @NotNull
    @DecimalMin(value = "0.0", inclusive = true)
    private BigDecimal hourlyRate;

    @DecimalMin(value = "0.0", inclusive = true)
    private BigDecimal baseSalary;

    @Size(max = 500)
    private String description;
}
