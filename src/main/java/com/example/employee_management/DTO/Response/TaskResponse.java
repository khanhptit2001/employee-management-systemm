package com.example.employee_management.DTO.Response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
public class TaskResponse {
    private UUID id;
    private String taskName;
    private Boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
