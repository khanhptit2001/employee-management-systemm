package com.example.employee_management.Controller;

import com.example.employee_management.DTO.Request.AssignPermissionsRequest;
import com.example.employee_management.DTO.Request.RoleCreationRequest;
import com.example.employee_management.DTO.Response.ApiResponse;
import com.example.employee_management.DTO.Response.PagedResponse;
import com.example.employee_management.DTO.Response.RoleResponse;
import com.example.employee_management.Service.RoleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/roles")
@RequiredArgsConstructor
public class RoleController {
    private final RoleService roleService;

    @GetMapping
    public ResponseEntity<ApiResponse<?>> getAllRoles(
            @RequestParam(value = "page", defaultValue = "0", required = false) int page,
            @RequestParam(value = "size", defaultValue = "10", required = false) int size,
            @RequestParam(value = "sortBy", defaultValue = "name", required = false) String sortBy,
            @RequestParam(value = "sortDir", defaultValue = "asc", required = false) String sortDir,
            @RequestParam(value = "search", defaultValue = "", required = false) String search
    ) {
        PagedResponse<RoleResponse> roles = roleService.getAllRoles(page, size, sortBy, sortDir, search);
        return ResponseEntity.ok(ApiResponse.success(200, roles, "Lay danh sach vai tro thanh cong!"));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<?>> createRole(@Valid @RequestBody RoleCreationRequest request) {
        return ResponseEntity.ok(ApiResponse.success(201, roleService.createRole(request), "Tao vai tro thanh cong!"));
    }

    @PatchMapping("/{roleId}")
    public ResponseEntity<ApiResponse<?>> updateRole(
            @PathVariable UUID roleId,
            @Valid @RequestBody RoleCreationRequest request) {
        return ResponseEntity.ok(ApiResponse.success(200, roleService.updateRole(roleId, request), "Cap nhat vai tro thanh cong!"));
    }

    @DeleteMapping("/{roleId}")
    public ResponseEntity<ApiResponse<?>> deleteRole(@PathVariable UUID roleId) {
        return ResponseEntity.ok(ApiResponse.success(200, roleService.deleteRole(roleId), "Xoa vai tro thanh cong!"));
    }

    @PostMapping("/assign-permissions")
    public ResponseEntity<ApiResponse<?>> assignPermissions(@RequestBody AssignPermissionsRequest request) {
        return ResponseEntity.ok(ApiResponse.success(200, roleService.assignPermissionsToRole(request), "Phan quyen cho vai tro thanh cong!"));
    }
}
