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
public class ProjectMemberWeeklySubmitResponse {
    private UUID userId;
    private String email;
    private String username;
    private String fullName;
    private String roleInProject;

    private UUID weeklySubmitId;
    private LocalDate weekStartDate;
    private LocalDate weekEndDate;
    private BigDecimal totalHours;
    private SubmitStatus submitStatus;
    private LocalDateTime submittedAt;

    private boolean hasSubmitted;
    private String submitMessage;
}
