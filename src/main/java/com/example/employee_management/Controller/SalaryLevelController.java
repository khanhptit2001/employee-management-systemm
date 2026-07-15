package com.example.employee_management.Controller;

import com.example.employee_management.DTO.Request.SalaryLevelRequest;
import com.example.employee_management.DTO.Response.ApiResponse;
import com.example.employee_management.DTO.Response.PagedResponse;
import com.example.employee_management.DTO.Response.SalaryLevelResponse;
import com.example.employee_management.Service.SalaryLevelService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/salary-levels")
@RequiredArgsConstructor
public class SalaryLevelController {
    private final SalaryLevelService salaryLevelService;

    @GetMapping
    public ResponseEntity<ApiResponse<?>> getAllSalaryLevels(
            @RequestParam(value = "page", defaultValue = "0", required = false) int page,
            @RequestParam(value = "size", defaultValue = "10", required = false) int size,
            @RequestParam(value = "sortBy", defaultValue = "createdAt", required = false) String sortBy,
            @RequestParam(value = "sortDir", defaultValue = "desc", required = false) String sortDir,
            @RequestParam(value = "search", defaultValue = "", required = false) String search) {
        PagedResponse<SalaryLevelResponse> salaryLevels = salaryLevelService.getAllSalaryLevels(page, size, sortBy, sortDir, search);
        return ResponseEntity.ok(ApiResponse.success(200, salaryLevels, "Lay danh sach salary level thanh cong!"));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<?>> createSalaryLevel(@Valid @RequestBody SalaryLevelRequest request) {
        return ResponseEntity.ok(ApiResponse.success(201, salaryLevelService.createSalaryLevel(request), "Tao salary level thanh cong!"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> getSalaryLevelById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(200, salaryLevelService.getSalaryLevelById(id), "Lay thong tin salary level thanh cong!"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> updateSalaryLevel(
            @PathVariable UUID id,
            @Valid @RequestBody SalaryLevelRequest request) {
        return ResponseEntity.ok(ApiResponse.success(200, salaryLevelService.updateSalaryLevel(id, request), "Cap nhat salary level thanh cong!"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> deleteSalaryLevel(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(200, salaryLevelService.deleteSalaryLevel(id), "Xoa salary level thanh cong!"));
    }
}
