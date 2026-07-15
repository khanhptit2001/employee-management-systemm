package com.example.employee_management.Controller;

import com.example.employee_management.DTO.Request.AssignUsersToProjectRequest;
import com.example.employee_management.DTO.Request.ProjectCreationRequest;
import com.example.employee_management.DTO.Response.ApiResponse;
import com.example.employee_management.DTO.Response.PagedResponse;
import com.example.employee_management.DTO.Response.ProjectMemberWeeklySubmitResponse;
import com.example.employee_management.DTO.Response.ProjectMinResponse;
import com.example.employee_management.DTO.Response.ProjectResponse;
import com.example.employee_management.DTO.Response.ProjectWithMembersResponse;
import com.example.employee_management.Service.ProjectService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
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
        PagedResponse<ProjectWithMembersResponse> projects = projectService.getAllProjects(page, size, sortBy, sortDir, search);
        return ResponseEntity.ok(ApiResponse.success(200, projects, "Lay danh sach project thanh cong!"));
    }

    @GetMapping("/{projectId}")
    public ResponseEntity<ApiResponse<?>> getProject(@PathVariable UUID projectId) {
        return ResponseEntity.ok(ApiResponse.success(200, projectService.getProject(projectId), "Lay project thanh cong!"));
    }

    @GetMapping("/{projectId}/members-weekly-submit")
    public ResponseEntity<ApiResponse<?>> getProjectMembersWithWeeklySubmitStatus(
            @PathVariable UUID projectId,
            @RequestParam("weekStartDate") LocalDate weekStartDate,
            @RequestParam("weekEndDate") LocalDate weekEndDate
    ) {
        List<ProjectMemberWeeklySubmitResponse> result = projectService.getProjectMembersWithWeeklySubmitStatus(
                projectId,
                weekStartDate,
                weekEndDate
        );
        return ResponseEntity.ok(ApiResponse.success(200, result, "Lay thanh vien project va trang thai weekly submit thanh cong!"));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<?>> getProjectsByUser(
            @PathVariable UUID userId,
            @RequestParam(value = "page", defaultValue = "0", required = false) int page,
            @RequestParam(value = "size", defaultValue = "10", required = false) int size,
            @RequestParam(value = "sortBy", defaultValue = "projectName", required = false) String sortBy,
            @RequestParam(value = "sortDir", defaultValue = "asc", required = false) String sortDir,
            @RequestParam(value = "search", defaultValue = "", required = false) String search
    ) {
        var projects = projectService.getProjectsByUser(userId, page, size, sortBy, sortDir, search);
        return ResponseEntity.ok(ApiResponse.success(200, projects, "Lay danh sach project cua user thanh cong!"));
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

    @PostMapping("/assign-users")
    public ResponseEntity<ApiResponse<?>> assignUsersToProject(
            @Valid @RequestBody AssignUsersToProjectRequest request) {
        return ResponseEntity.ok(ApiResponse.success(200, projectService.assignProjectMember(request), "Gan user cho project thanh cong!"));
    }


}

