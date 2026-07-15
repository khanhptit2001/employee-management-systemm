package com.example.employee_management.DTO.Response;

import com.example.employee_management.Enum.FineStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FineResponse {
    private UUID id;
    private UUID employeeId;
    private String employeeName;
    private UUID unlockRequestId;
    private BigDecimal amount;
    private String reason;
    private FineStatus status;
    private LocalDateTime paidAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
