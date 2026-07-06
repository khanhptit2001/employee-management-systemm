package com.example.employee_management.Service;

import com.example.employee_management.DTO.Response.PagedResponse;
import com.example.employee_management.DTO.Response.ProjectResponse;
import com.example.employee_management.DTO.Request.ProjectCreationRequest;

import java.util.UUID;

public interface ProjectService {
    public PagedResponse<ProjectResponse> getAllProjects(int page, int size, String sortBy, String sortDir, String search);

    public ProjectResponse createProject(ProjectCreationRequest request);

    public ProjectResponse updateProject(UUID id, ProjectCreationRequest request);

    public ProjectResponse deleteProject(UUID id);
}

