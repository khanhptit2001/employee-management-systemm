package com.example.employee_management.DTO.Response;

import com.example.employee_management.Enum.UnlockStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UnlockRequestResponse {
    private UUID id;
    private UUID employeeId;
    private String employeeName;
    private UUID weeklySubmitId;
    private String reason;
    private UnlockStatus status;
    private String rejectReason;
    private LocalDateTime openedAt;
    private LocalDateTime expiredAt;
    private UUID approverId;
    private String approverName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

