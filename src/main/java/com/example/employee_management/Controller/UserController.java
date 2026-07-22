package com.example.employee_management.Controller;

import com.example.employee_management.DTO.Request.AssignRolesRequest;
import com.example.employee_management.DTO.Request.UserCreationRequest;
import com.example.employee_management.DTO.Request.UserUpdateRequest;
import com.example.employee_management.DTO.Response.ApiResponse;
import com.example.employee_management.DTO.Response.PagedResponse;
import com.example.employee_management.Service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Slf4j
public class UserController {
    private final UserService userService;

    // CREATE - Tao nguoi dung
    @PostMapping
    public ResponseEntity<ApiResponse<?>> createUser(@Valid @RequestBody UserCreationRequest request) {
        return ResponseEntity.ok(ApiResponse.success(201, userService.createUser(request), "Tao nguoi dung thanh cong!"));
    }

    // READ - Lay tat ca nguoi dung
    @GetMapping
//    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<?>> getAllUsers(
            @RequestParam(value = "page", defaultValue = "0", required = false) int page,
            @RequestParam(value = "size", defaultValue = "10", required = false) int size,
            @RequestParam(value = "sortBy", defaultValue = "createdAt", required = false) String sortBy,
            @RequestParam(value = "sortDir", defaultValue = "desc", required = false) String sortDir,
            @RequestParam(value = "search", defaultValue = "", required = false) String search
    ) {
        return ResponseEntity.ok(ApiResponse.success(200, userService.getAllUser(page, size, sortBy, sortDir, search), "Lay danh sach nguoi dung thanh cong!"));
    }

    @GetMapping("/base-infor/{userId}")
    public ResponseEntity<ApiResponse<?>> getUserById(@PathVariable UUID userId) {
        return ResponseEntity.ok(ApiResponse.success(200, userService.findUserBaseInfor(userId), "Lay thong tin nguoi dung thanh cong!"));
    }

    @GetMapping("/infor/{userId}")
    public ResponseEntity<ApiResponse<?>> getUserInforById(@PathVariable UUID userId) {
        return ResponseEntity.ok(ApiResponse.success(200, userService.getUserFullInfor(userId), "Lay thong tin nguoi dung thanh cong!"));
    }

    @PutMapping("/{userId}")
    public ResponseEntity<ApiResponse<?>> updateUser(
            @PathVariable UUID userId,
            @Valid @RequestBody UserUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success(200, userService.updateUser(request, userId), "Cap nhat thong tin nguoi dung thanh cong!"));
    }

    @DeleteMapping("/{userId}")
//    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<?>> deleteUser(@PathVariable UUID userId) {
        userService.deleteUser(userId);
        return ResponseEntity.ok(ApiResponse.success(200, null, "Xoa nguoi dung thanh cong!"));
    }
    // Assign roles to user
//    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/assign-roles")
    public ResponseEntity<ApiResponse<?>> assignRolesToUser(@Valid @RequestBody AssignRolesRequest request) {
        var authorities = SecurityContextHolder.getContext().getAuthentication().getAuthorities();
        log.info("Danh sách quyền của user hiện tại: {}", authorities);
        return ResponseEntity.ok(ApiResponse.success(200, userService.assignRolesToUser(request), "Phan vai tro cho nguoi dung thanh cong!"));
    }
}
