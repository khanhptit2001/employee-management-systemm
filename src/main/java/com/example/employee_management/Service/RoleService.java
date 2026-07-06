package com.example.employee_management.Service;


import com.example.employee_management.DTO.Request.AssignPermissionsRequest;
import com.example.employee_management.DTO.Request.RoleCreationRequest;
import com.example.employee_management.DTO.Response.PagedResponse;
import com.example.employee_management.DTO.Response.RolePermissionAssignmentResponse;
import com.example.employee_management.DTO.Response.RoleResponse;
import com.example.employee_management.Entity.RolePermission;

import java.util.UUID;

public interface RoleService {
    public PagedResponse<RoleResponse> getAllRoles(int page, int size, String sortBy, String sortDir, String search);

    public RoleResponse createRole(RoleCreationRequest request);

    public RoleResponse updateRole(UUID id,  RoleCreationRequest request);

    public RoleResponse deleteRole(UUID id);

    public RolePermissionAssignmentResponse assignPermissionsToRole(AssignPermissionsRequest request);
}
