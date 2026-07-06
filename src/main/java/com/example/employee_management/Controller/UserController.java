package com.example.employee_management.Controller;

import com.example.employee_management.DTO.Request.AssignRolesRequest;
import com.example.employee_management.DTO.Request.UserCreationRequest;
import com.example.employee_management.DTO.Response.ApiResponse;
import com.example.employee_management.Service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Slf4j
public class UserController {
    private final UserService userService;

    @PostMapping
    public ResponseEntity<ApiResponse<?>> createUser(@Valid @RequestBody UserCreationRequest request) {
        return ResponseEntity.ok(ApiResponse.success(201, userService.createUser(request), "Tao nguoi dung thanh cong!"));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/assign-roles")
    public ResponseEntity<ApiResponse<?>> assignRolesToUser(@Valid @RequestBody AssignRolesRequest request) {
        var authorities = SecurityContextHolder.getContext().getAuthentication().getAuthorities();
        log.info("Danh sách quyền của user hiện tại: {}", authorities);
        return ResponseEntity.ok(ApiResponse.success(200, userService.assignRolesToUser(request), "Phan vai tro cho nguoi dung thanh cong!"));
    }
}
