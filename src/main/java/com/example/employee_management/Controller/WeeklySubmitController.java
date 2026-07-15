package com.example.employee_management.Controller;

import com.example.employee_management.DTO.Request.WeeklyRemindRequest;
import com.example.employee_management.DTO.Request.WeeklySubmitRequest;
import com.example.employee_management.DTO.Request.WeeklySubmitRejectRequest;
import com.example.employee_management.DTO.Request.WeeklySubmitUpdateRequest;
import com.example.employee_management.DTO.Response.ApiResponse;
import com.example.employee_management.DTO.Response.PagedResponse;
import com.example.employee_management.DTO.Response.WeeklySubmitResponse;
import com.example.employee_management.Service.WeeklySubmitService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/weekly-submits")
@RequiredArgsConstructor
public class WeeklySubmitController {
    private final WeeklySubmitService weeklySubmitService;

    @GetMapping
    public ResponseEntity<ApiResponse<?>> getAllWeeklySubmits(
            @RequestParam(value = "page", defaultValue = "0", required = false) int page,
            @RequestParam(value = "size", defaultValue = "10", required = false) int size,
            @RequestParam(value = "sortBy", defaultValue = "createdAt", required = false) String sortBy,
            @RequestParam(value = "sortDir", defaultValue = "desc", required = false) String sortDir
    ) {
        PagedResponse<WeeklySubmitResponse> weeklySubmits = weeklySubmitService.getAllWeeklySubmits(page, size, sortBy, sortDir);
        return ResponseEntity.ok(ApiResponse.success(200, weeklySubmits, "Lay danh sach weekly submit thanh cong!"));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<?>> createWeeklySubmit(@Valid @RequestBody WeeklySubmitRequest request) {
        WeeklySubmitResponse response = weeklySubmitService.submitWeek(request);
        return ResponseEntity.ok(ApiResponse.success(201, response, "Tao weekly submit thanh cong!"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> getWeeklySubmit(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(200, weeklySubmitService.getWeeklySubmit(id), "Lay thong tin weekly submit thanh cong!"));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> updateWeeklySubmit(
            @PathVariable UUID id,
            @Valid @RequestBody WeeklySubmitUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success(200, weeklySubmitService.updateWeeklySubmit(id, request), "Cap nhat weekly submit thanh cong!"));
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<ApiResponse<?>> approveWeeklySubmit(
            @PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(200, weeklySubmitService.approveWeeklySubmit(id), "Phe duyet weekly submit thanh cong!"));
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<ApiResponse<?>> rejectWeeklySubmit(
            @PathVariable UUID id,
            @Valid @RequestBody WeeklySubmitRejectRequest request) {
        return ResponseEntity.ok(ApiResponse.success(200, weeklySubmitService.rejectWeeklySubmit(id, request), "Tu choi weekly submit thanh cong!"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> deleteWeeklySubmit(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(200, weeklySubmitService.deleteWeeklySubmit(id), "Xoa weekly submit thanh cong!"));
    }

    @PostMapping("/remind/{userId}")
    public ResponseEntity<ApiResponse<?>> remindWeeklySubmit(@Valid @RequestBody WeeklyRemindRequest request) {
        weeklySubmitService.remindWeeklySubmit(request);
        return ResponseEntity.ok(ApiResponse.success(200, null, "Da gui nhac nho weekly submit thanh cong!"));
    }
}
