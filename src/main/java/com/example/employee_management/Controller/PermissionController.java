package com.example.employee_management.Controller;

import com.example.employee_management.DTO.Request.PermissionCreationRequest;
import com.example.employee_management.DTO.Response.ApiResponse;
import com.example.employee_management.DTO.Response.PagedResponse;
import com.example.employee_management.DTO.Response.PermissionResponse;
import com.example.employee_management.Service.PermissionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/permissions")
@RequiredArgsConstructor
public class PermissionController {
    private final PermissionService permissionService;

    @GetMapping
    public ResponseEntity<ApiResponse<?>> getAllPermissions(
            @RequestParam(value = "page", defaultValue = "0", required = false) int page,
            @RequestParam(value = "size", defaultValue = "10", required = false) int size,
            @RequestParam(value = "sortBy", defaultValue = "name", required = false) String sortBy,
            @RequestParam(value = "sortDir", defaultValue = "asc", required = false) String sortDir,
            @RequestParam(value = "search", defaultValue = "", required = false) String search
    ) {
        PagedResponse<PermissionResponse> permissions = permissionService.getAllPermissions(page, size, sortBy, sortDir, search);
        return ResponseEntity.ok(ApiResponse.success(200, permissions, "Lấy danh sách permission thành công!"));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<?>> createPermission(@Valid @RequestBody PermissionCreationRequest request) {
        return ResponseEntity.ok(ApiResponse.success(201, permissionService.createPermission(request), "Tạo permission thành công!"));
    }

    @PatchMapping("/{permissionId}")
    public ResponseEntity<ApiResponse<?>> updatePermission(
            @PathVariable UUID permissionId,
            @Valid @RequestBody PermissionCreationRequest request) {
        return ResponseEntity.ok(ApiResponse.success(200, permissionService.updatePermission(permissionId, request), "Cập nhật permission thành công!"));
    }

    @DeleteMapping("/{permissionId}")
    public ResponseEntity<ApiResponse<?>> deletePermission(@PathVariable UUID permissionId) {
        return ResponseEntity.ok(ApiResponse.success(200, permissionService.deletePermission(permissionId), "Xóa permission thành công!"));
    }
}

