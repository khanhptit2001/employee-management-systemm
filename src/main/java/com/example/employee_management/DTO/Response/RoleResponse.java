package com.example.employee_management.DTO.Response;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

import com.example.employee_management.Entity.RolePermission;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoleResponse {
    private UUID id;
    private String name;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Set<String> assignedPermissions;
}
