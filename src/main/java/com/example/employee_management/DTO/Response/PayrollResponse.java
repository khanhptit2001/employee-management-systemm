package com.example.employee_management.DTO.Response;

import com.example.employee_management.Enum.PayrollStatus;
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
public class PayrollResponse {
    private UUID id;
    private UUID employeeId;
    private String employeeName;
    private String employeeEmail;
    private String salaryLevelName;
    private Integer month;
    private Integer year;
    private BigDecimal totalApprovedHours;
    private BigDecimal hourlyRateAtTime;
    private BigDecimal baseSalaryAtTime;
    private BigDecimal grossSalary;
    private BigDecimal totalFines;
    private BigDecimal netSalary;
    private PayrollStatus paymentStatus;
    private LocalDateTime paidAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
