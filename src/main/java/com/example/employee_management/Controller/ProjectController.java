package com.example.employee_management.Controller;

import com.example.employee_management.DTO.Request.ProjectCreationRequest;
import com.example.employee_management.DTO.Response.ApiResponse;
import com.example.employee_management.DTO.Response.PagedResponse;
import com.example.employee_management.DTO.Response.ProjectResponse;
import com.example.employee_management.Service.ProjectService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/projects")
@RequiredArgsConstructor
public class ProjectController {
    private final ProjectService projectService;

    @GetMapping
    public ResponseEntity<ApiResponse<?>> getAllProjects(
            @RequestParam(value = "page", defaultValue = "0", required = false) int page,
            @RequestParam(value = "size", defaultValue = "10", required = false) int size,
            @RequestParam(value = "sortBy", defaultValue = "projectName", required = false) String sortBy,
            @RequestParam(value = "sortDir", defaultValue = "asc", required = false) String sortDir,
            @RequestParam(value = "search", defaultValue = "", required = false) String search
    ) {
        PagedResponse<ProjectResponse> projects = projectService.getAllProjects(page, size, sortBy, sortDir, search);
        return ResponseEntity.ok(ApiResponse.success(200, projects, "Lay danh sach project thanh cong!"));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<?>> createProject(@Valid @RequestBody ProjectCreationRequest request) {
        return ResponseEntity.ok(ApiResponse.success(201, projectService.createProject(request), "Tao project thanh cong!"));
    }

    @PatchMapping("/{projectId}")
    public ResponseEntity<ApiResponse<?>> updateProject(
            @PathVariable UUID projectId,
            @Valid @RequestBody ProjectCreationRequest request) {
        return ResponseEntity.ok(ApiResponse.success(200, projectService.updateProject(projectId, request), "Cap nhat project thanh cong!"));
    }

    @DeleteMapping("/{projectId}")
    public ResponseEntity<ApiResponse<?>> deleteProject(@PathVariable UUID projectId) {
        return ResponseEntity.ok(ApiResponse.success(200, projectService.deleteProject(projectId), "Xoa project thanh cong!"));
    }
}

