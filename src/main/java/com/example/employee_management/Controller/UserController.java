package com.example.employee_management.Controller;

import com.example.employee_management.DTO.Request.UserCreationRequest;
import com.example.employee_management.DTO.Response.ApiResponse;
import com.example.employee_management.Service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    public ResponseEntity<ApiResponse<?>> createUser(@Valid @RequestBody UserCreationRequest request) {
        return ResponseEntity.ok(ApiResponse.success(userService.createUser(request)));
    }
}
