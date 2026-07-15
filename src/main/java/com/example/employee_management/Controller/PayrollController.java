package com.example.employee_management.Controller;

import com.example.employee_management.DTO.Request.PayrollRequest;
import com.example.employee_management.DTO.Response.ApiResponse;
import com.example.employee_management.DTO.Response.PagedResponse;
import com.example.employee_management.DTO.Response.PayrollResponse;
import com.example.employee_management.Enum.PayrollStatus;
import com.example.employee_management.Service.PayrollService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/payrolls")
@RequiredArgsConstructor
public class PayrollController {
    private final PayrollService payrollService;

    @GetMapping
    public ResponseEntity<ApiResponse<?>> getAllPayrolls(
            @RequestParam(value = "page", defaultValue = "0", required = false) int page,
            @RequestParam(value = "size", defaultValue = "10", required = false) int size,
            @RequestParam(value = "sortBy", defaultValue = "createdAt", required = false) String sortBy,
            @RequestParam(value = "sortDir", defaultValue = "desc", required = false) String sortDir,
            @RequestParam(value = "month", required = false) Integer month,
            @RequestParam(value = "year", required = false) Integer year) {
        PagedResponse<PayrollResponse> payrolls = payrollService.getAllPayrolls(page, size, sortBy, sortDir, month, year);
        return ResponseEntity.ok(ApiResponse.success(200, payrolls, "Lay danh sach payroll thanh cong!"));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<?>> createPayroll(@Valid @RequestBody PayrollRequest request) {
        return ResponseEntity.ok(ApiResponse.success(201, payrollService.createPayroll(request), "Tao payroll thanh cong!"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> getPayrollById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(200, payrollService.getPayrollById(id), "Lay thong tin payroll thanh cong!"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> updatePayroll(
            @PathVariable UUID id,
            @Valid @RequestBody PayrollRequest request) {
        return ResponseEntity.ok(ApiResponse.success(200, payrollService.updatePayroll(id, request), "Cap nhat payroll thanh cong!"));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<?>> changePayrollStatus(
            @PathVariable UUID id,
            @RequestParam PayrollStatus status) {
        return ResponseEntity.ok(ApiResponse.success(200, payrollService.changePayrollStatus(id, status), "Cap nhat trang thai payroll thanh cong!"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> deletePayroll(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(200, payrollService.deletePayroll(id), "Xoa payroll thanh cong!"));
    }
}
