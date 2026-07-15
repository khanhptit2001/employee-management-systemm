package com.example.employee_management.Service;

import com.example.employee_management.DTO.Request.AssignUsersToProjectRequest;
import com.example.employee_management.DTO.Response.ProjectMemberWeeklySubmitResponse;
import com.example.employee_management.DTO.Response.PagedResponse;
import com.example.employee_management.DTO.Response.ProjectMemberAssignmentResponse;
import com.example.employee_management.DTO.Response.ProjectWithMembersResponse;
import com.example.employee_management.DTO.Response.ProjectResponse;
import com.example.employee_management.DTO.Request.ProjectCreationRequest;

import java.time.LocalDate;
import java.util.List;
import com.example.employee_management.DTO.Response.ProjectMinResponse;
import java.util.UUID;

public interface ProjectService {
    PagedResponse<ProjectWithMembersResponse> getAllProjects(int page, int size, String sortBy, String sortDir, String search);

    ProjectWithMembersResponse getProject(UUID id);

    ProjectResponse createProject(ProjectCreationRequest request);

    ProjectResponse updateProject(UUID id, ProjectCreationRequest request);

    ProjectResponse deleteProject(UUID id);

    ProjectMemberAssignmentResponse assignProjectMember(AssignUsersToProjectRequest request);

    List<ProjectMemberWeeklySubmitResponse> getProjectMembersWithWeeklySubmitStatus(
            UUID projectId,
            LocalDate weekStartDate,
            LocalDate weekEndDate
    );

    PagedResponse<ProjectMinResponse> getProjectsByUser(UUID userId, int page, int size, String sortBy, String sortDir, String search);
}

