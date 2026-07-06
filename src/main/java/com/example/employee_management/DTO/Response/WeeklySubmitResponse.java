package com.example.employee_management.DTO.Response;

import com.example.employee_management.Enum.SubmitStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WeeklySubmitResponse {
    private UUID id;
    private UUID employeeId;
    private String employeeName;
    private String employeeEmail;
    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal totalHours;
    private SubmitStatus status;
    private LocalDateTime submittedAt;

    // Thông tin người duyệt (nếu có)
    private UUID approvedById;
    private String approvedByName;
    private LocalDateTime approvedAt;

    private String pmComment;
}
