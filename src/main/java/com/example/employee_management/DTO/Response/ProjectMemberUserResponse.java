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
public class ProjectMemberUserResponse {
    private UUID userId;
    private String email;
    private String username;
    private String fullName;
    private String roleInProject;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

