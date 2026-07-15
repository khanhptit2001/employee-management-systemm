package com.example.employee_management.DTO.Request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WeeklyRemindRequest {
    @NotNull(message = "USER_ID_REQUIRED")
    private UUID  userId;

    private LocalDate weekStartDate;

    private LocalDate weekEndDate;
}
