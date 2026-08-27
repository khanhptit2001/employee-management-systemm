package com.example.employee_management.DTO.Response;

import com.example.employee_management.Enum.SubmitStatus;
import com.example.employee_management.Enum.WorkType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DailySubmitResponse {
    private UUID id;
    private UserDetailResponse employee;
    private ProjectMinResponse project;
    private TaskMinResponse task;
    private UUID weeklySubmitId;
    private LocalDate date;
    private BigDecimal hoursWorked;
    private String workDescription;
    private WorkType workType;
    private SubmitStatus status;
    private List<SubmitAttachmentResponse> attachments;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
