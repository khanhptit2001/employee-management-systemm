package com.example.employee_management.DTO.Response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RolePermissionAssignmentResponse {
    private UUID roleId;
    private String roleName;
    private Set<String> assignedPermissions; // Trả về danh sách tên Permission cho tiện theo dõi
}
