package com.example.employee_management.Controller;

import com.example.employee_management.DTO.Request.UnlockRequestCreationRequest;
import com.example.employee_management.DTO.Request.UnlockRequestApprovalRequest;
import com.example.employee_management.DTO.Response.ApiResponse;
import com.example.employee_management.DTO.Response.PagedResponse;
import com.example.employee_management.DTO.Response.UnlockRequestResponse;
import com.example.employee_management.Service.UnlockService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/unlock-requests")
@RequiredArgsConstructor
public class UnlockController {
    private final UnlockService unlockService;

    @GetMapping
    public ResponseEntity<ApiResponse<?>> getAllUnlockRequests(
            @RequestParam(value = "page", defaultValue = "0", required = false) int page,
            @RequestParam(value = "size", defaultValue = "10", required = false) int size,
            @RequestParam(value = "sortBy", defaultValue = "createdAt", required = false) String sortBy,
            @RequestParam(value = "sortDir", defaultValue = "desc", required = false) String sortDir
    ) {
        PagedResponse<UnlockRequestResponse> unlockRequests = unlockService.getAllUnlockRequests(page, size, sortBy, sortDir);
        return ResponseEntity.ok(ApiResponse.success(200, unlockRequests, "Lay danh sach yeu cau mo khoa thanh cong!"));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<?>> createUnlockRequest(@Valid @RequestBody UnlockRequestCreationRequest request) {
        return ResponseEntity.ok(ApiResponse.success(201, unlockService.createUnlockRequest(request), "Tao yeu cau mo khoa thanh cong!"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> getUnlockRequestById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(200, unlockService.getUnlockRequestById(id), "Lay thong tin yeu cau mo khoa thanh cong!"));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> updateUnlockRequest(
            @PathVariable UUID id,
            @Valid @RequestBody UnlockRequestCreationRequest request) {
        return ResponseEntity.ok(ApiResponse.success(200, unlockService.updateUnlockRequest(id, request), "Cap nhat yeu cau mo khoa thanh cong!"));
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<ApiResponse<?>> approveUnlockRequest(
            @PathVariable UUID id,
            @Valid @RequestBody UnlockRequestApprovalRequest request) {
        return ResponseEntity.ok(ApiResponse.success(200, unlockService.approveUnlockRequest(id, request), "Phe duyet yeu cau mo khoa thanh cong!"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> deleteUnlockRequest(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(200, unlockService.deleteUnlockRequest(id), "Xoa yeu cau mo khoa thanh cong!"));
    }
}

