package com.example.employee_management.Controller;

import com.example.employee_management.DTO.Request.TaskCreationRequest;
import com.example.employee_management.DTO.Response.ApiResponse;
import com.example.employee_management.DTO.Response.PagedResponse;
import com.example.employee_management.DTO.Response.TaskResponse;
import com.example.employee_management.Service.TaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/tasks")
@RequiredArgsConstructor
public class TaskController {
    private final TaskService taskService;

    @GetMapping
    public ResponseEntity<ApiResponse<?>> getAllTasks(
            @RequestParam(value = "page", defaultValue = "0", required = false) int page,
            @RequestParam(value = "size", defaultValue = "10", required = false) int size,
            @RequestParam(value = "sortBy", defaultValue = "taskName", required = false) String sortBy,
            @RequestParam(value = "sortDir", defaultValue = "asc", required = false) String sortDir,
            @RequestParam(value = "search", defaultValue = "", required = false) String search
    ) {
        PagedResponse<TaskResponse> tasks = taskService.getAllTasks(page, size, sortBy, sortDir, search);
        return ResponseEntity.ok(ApiResponse.success(200, tasks, "Lay danh sach task thanh cong!"));
    }

    @GetMapping("/{taskId}")
    public ResponseEntity<ApiResponse<?>> getTask(@PathVariable UUID taskId) {
        return ResponseEntity.ok(ApiResponse.success(200, taskService.getTask(taskId), "Lay task thanh cong!"));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<?>> createTask(@Valid @RequestBody TaskCreationRequest request) {
        return ResponseEntity.ok(ApiResponse.success(201, taskService.createTask(request), "Tao task thanh cong!"));
    }

    @PatchMapping("/{taskId}")
    public ResponseEntity<ApiResponse<?>> updateTask(
            @PathVariable UUID taskId,
            @Valid @RequestBody TaskCreationRequest request) {
        return ResponseEntity.ok(ApiResponse.success(200, taskService.updateTask(taskId, request), "Cap nhat task thanh cong!"));
    }

    @DeleteMapping("/{taskId}")
    public ResponseEntity<ApiResponse<?>> deleteTask(@PathVariable UUID taskId) {
        return ResponseEntity.ok(ApiResponse.success(200, taskService.deleteTask(taskId), "Xoa task thanh cong!"));
    }
}
