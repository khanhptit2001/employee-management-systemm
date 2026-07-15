package com.example.employee_management.Controller;

import com.example.employee_management.DTO.Response.ApiResponse;
import com.example.employee_management.Service.AdminConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/config")
@RequiredArgsConstructor
public class AdminConfigController {
    private final AdminConfigService adminConfigService;

    @GetMapping("/cron-jobs")
    public ResponseEntity<ApiResponse<?>> getAllCronJobs() {
        return ResponseEntity.ok(ApiResponse.success(200, adminConfigService.getAllCronConfigs(), "Lay danh sach cron job thanh cong!"));
    }

    @GetMapping("/cron-jobs/{jobKey}")
    public ResponseEntity<ApiResponse<?>> getCronJob(@PathVariable String jobKey) {
        return ResponseEntity.ok(ApiResponse.success(200, adminConfigService.getCronConfig(jobKey), "Lay thong tin cron job thanh cong!"));
    }

    @PostMapping("/update-cron")
    public ResponseEntity<ApiResponse<?>> updateCronConfig(
            @RequestParam String jobKey,
            @RequestParam String cronExpression,
            @RequestParam(defaultValue = "Asia/Ho_Chi_Minh") String timezone,
            @RequestParam(defaultValue = "true") Boolean enabled) {

        adminConfigService.updateCronConfig(jobKey, cronExpression, timezone, enabled);
        return ResponseEntity.ok(ApiResponse.success(200, null, "Ap dung cau hinh dong thanh cong cho Job Key: " + jobKey));
    }

    @DeleteMapping("/cron-jobs/{jobKey}")
    public ResponseEntity<ApiResponse<?>> deleteCronJob(@PathVariable String jobKey) {
        adminConfigService.deleteCronConfig(jobKey);
        return ResponseEntity.ok(ApiResponse.success(200, null, "Xoa cron job thanh cong!"));
    }

    @GetMapping("/cron-jobs/history")
    public ResponseEntity<ApiResponse<?>> getCronJobHistory(
            @RequestParam(required = false) String jobKey,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Page<?> history = adminConfigService.getCronJobHistory(jobKey, page, size);
        return ResponseEntity.ok(ApiResponse.success(200, history, "Lay lich su chay cron job thanh cong!"));
    }
}
