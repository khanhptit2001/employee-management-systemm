package com.example.employee_management.Controller;

import com.example.employee_management.DTO.Request.DailySubmitCreationRequest;
import com.example.employee_management.DTO.Request.DailySubmitSearchRequest;
import com.example.employee_management.DTO.Request.DailySubmitWeekRequest;
import com.example.employee_management.DTO.Response.ApiResponse;
import com.example.employee_management.Service.DailySubmitService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/daily-submits")
@RequiredArgsConstructor
public class DailySubmitController {

	private final DailySubmitService dailySubmitService;


	@PostMapping
	@PreAuthorize("hasAuthority('DAILY_SUBMIT_CREATE')")
	public ResponseEntity<ApiResponse<?>> createDailySubmit(@Valid @RequestBody DailySubmitCreationRequest request) {
		return ResponseEntity.ok(ApiResponse.success(201, dailySubmitService.createSubmit(request), "Tao daily submit thanh cong!"));
	}

	@GetMapping("/weekly")
	public ResponseEntity<ApiResponse<?>> getDailySubmitsByEmployeeAndDate(@Valid @ModelAttribute DailySubmitWeekRequest request) {
		return ResponseEntity.ok(ApiResponse.success(200, dailySubmitService.getWeeklyTimeSheet(request), "Lay danh sach daily submit thanh cong!"));
	}

	@PatchMapping("/{dailySubmitId}")
	public ResponseEntity<ApiResponse<?>> updateDailySubmit(@PathVariable String dailySubmitId, @Valid @RequestBody DailySubmitCreationRequest request) {
		return ResponseEntity.ok(ApiResponse.success(200, dailySubmitService.updateDailySubmit(java.util.UUID.fromString(dailySubmitId), request), "Cap nhat daily submit thanh cong!"));
	}

	@DeleteMapping("/{dailySubmitId}")
	public ResponseEntity<ApiResponse<?>> deleteDailySubmit(@PathVariable String dailySubmitId) {
		return ResponseEntity.ok(ApiResponse.success(200, dailySubmitService.deleteDailySubmit(java.util.UUID.fromString(dailySubmitId)), "Xoa daily submit thanh cong!"));
	}
}
