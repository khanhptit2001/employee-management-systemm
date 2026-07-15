package com.example.employee_management.DTO.Request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssignUsersToProjectRequest {
    @NotNull(message = "Project ID không được để trống")
    private UUID projectId;

    @NotNull(message = "Danh sách user không được để trống")
    private Set<UUID> userIds;

    // Optional: vai trò người dùng trong dự án (e.g., "Developer", "QA", "Leader")
    private String roleInProject;
}