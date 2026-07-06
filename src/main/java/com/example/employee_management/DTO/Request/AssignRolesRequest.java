package com.example.employee_management.DTO.Request;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.Set;
import java.util.UUID;

@Data
public class AssignRolesRequest {
    @NotNull(message = "User ID không được để trống")
    private UUID userId;

    @NotNull(message = "Role ID không được để trống")
    private Set<UUID> roleIds;
}
