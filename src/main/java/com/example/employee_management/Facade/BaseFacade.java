package com.example.employee_management.Facade;

import com.example.employee_management.DTO.Response.ApiResponse;
import org.springframework.http.ResponseEntity;

public abstract class BaseFacade {
    protected ResponseEntity<?> success(Object response) {
        return ResponseEntity.ok(ApiResponse.success(200,response, "Success"));
    }
}
