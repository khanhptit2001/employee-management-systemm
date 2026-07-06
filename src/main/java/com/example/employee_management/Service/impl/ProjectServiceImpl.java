package com.example.employee_management.Service.impl;

import com.example.employee_management.DTO.Request.ProjectCreationRequest;
import com.example.employee_management.DTO.Response.PagedResponse;
import com.example.employee_management.DTO.Response.ProjectResponse;
import com.example.employee_management.Enum.ErrorCode;
import com.example.employee_management.Entity.Project;
import com.example.employee_management.Exception.AppException;
import com.example.employee_management.Mapper.ProjectMapper;
import com.example.employee_management.Repository.ProjectRepository;
import com.example.employee_management.Service.ProjectService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProjectServiceImpl implements ProjectService {
    private final ProjectRepository projectRepository;
    private final ProjectMapper projectMapper;

    @Override
    public PagedResponse<ProjectResponse> getAllProjects(int page, int size, String sortBy, String sortDir, String search) {
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Project> projectPage;
        if (search != null && !search.trim().isEmpty()) {
            projectPage = projectRepository.findByProjectNameContainingIgnoreCaseAndIsDeletedFalse(search.trim(), pageable);
        } else {
            projectPage = projectRepository.findByIsDeletedFalse(pageable);
        }

        PagedResponse<ProjectResponse> pagedResponse = PagedResponse.<ProjectResponse>builder()
                .content(projectMapper.toProjectResponseList(projectPage.getContent()))
                .page(projectPage.getNumber())
                .size(projectPage.getSize())
                .totalElements(projectPage.getTotalElements())
                .totalPages(projectPage.getTotalPages())
                .last(projectPage.isLast())
                .build();
        return pagedResponse;
    }

    @Override
    public ProjectResponse createProject(ProjectCreationRequest request) {
        if (projectRepository.existsByProjectName(request.getProjectName())) {
            throw new AppException(ErrorCode.PROJECT_EXIST);
        }
        Project newProject = projectMapper.toEntity(request);
        return projectMapper.toProjectResponse(projectRepository.save(newProject));
    }

    @Override
    public ProjectResponse updateProject(UUID id, ProjectCreationRequest request) {
        Project project = projectRepository.findByIdAndIsDeletedFalse(id).orElseThrow(() -> new AppException(ErrorCode.PROJECT_NOT_FOUND));
        if (projectRepository.existsByProjectName(request.getProjectName())) {
            throw new AppException(ErrorCode.PROJECT_EXIST);
        }
        project.setProjectName(request.getProjectName());
        project.setDescription(request.getDescription());
        project.setStartDate(request.getStartDate());
        project.setEndDate(request.getEndDate());
        if (request.getStatus() != null) project.setStatus(request.getStatus());
        return projectMapper.toProjectResponse(projectRepository.save(project));
    }

    @Override
    public ProjectResponse deleteProject(UUID id) {
        Project project = projectRepository.findByIdAndIsDeletedFalse(id).orElseThrow(() -> new AppException(ErrorCode.PROJECT_NOT_FOUND));
        projectRepository.delete(project);
        return projectMapper.toProjectResponse(project);
    }
}

