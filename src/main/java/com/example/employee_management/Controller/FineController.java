package com.example.employee_management.Controller;

import com.example.employee_management.DTO.Request.FineCreationRequest;
import com.example.employee_management.DTO.Response.ApiResponse;
import com.example.employee_management.DTO.Response.FineResponse;
import com.example.employee_management.DTO.Response.PagedResponse;
import com.example.employee_management.Service.FineService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/fines")
@RequiredArgsConstructor
public class FineController {
    private final FineService fineService;

    @GetMapping
    public ResponseEntity<ApiResponse<?>> getAllFines(
            @RequestParam(value = "page", defaultValue = "0", required = false) int page,
            @RequestParam(value = "size", defaultValue = "10", required = false) int size,
            @RequestParam(value = "sortBy", defaultValue = "createdAt", required = false) String sortBy,
            @RequestParam(value = "sortDir", defaultValue = "desc", required = false) String sortDir,
            @RequestParam(value = "search", defaultValue = "", required = false) String search
    ) {
        PagedResponse<FineResponse> fines = fineService.getAllFines(page, size, sortBy, sortDir, search);
        return ResponseEntity.ok(ApiResponse.success(200, fines, "Lay danh sach fine thanh cong!"));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<?>> createFine(@Valid @RequestBody FineCreationRequest request) {
        return ResponseEntity.ok(ApiResponse.success(201, fineService.createFine(request), "Tao fine thanh cong!"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> getFineById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(200, fineService.getFineById(id), "Lay thong tin fine thanh cong!"));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> updateFine(
            @PathVariable UUID id,
            @Valid @RequestBody FineCreationRequest request) {
        return ResponseEntity.ok(ApiResponse.success(200, fineService.updateFine(id, request), "Cap nhat fine thanh cong!"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> deleteFine(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(200, fineService.deleteFine(id), "Xoa fine thanh cong!"));
    }
}
