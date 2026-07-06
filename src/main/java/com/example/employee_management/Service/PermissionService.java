package com.example.employee_management.Service;

import com.example.employee_management.DTO.Request.PermissionCreationRequest;
import com.example.employee_management.DTO.Response.PermissionResponse;
import com.example.employee_management.DTO.Response.PagedResponse;

import java.util.UUID;

public interface PermissionService {
    PagedResponse<PermissionResponse> getAllPermissions(int page, int size, String sortBy, String sortDir, String search);

    PermissionResponse createPermission(PermissionCreationRequest request);

    PermissionResponse updatePermission(UUID id, PermissionCreationRequest request);

    PermissionResponse deletePermission(UUID id);
}

