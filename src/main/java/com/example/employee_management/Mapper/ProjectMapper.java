package com.example.employee_management.Mapper;

import com.example.employee_management.DTO.Request.ProjectCreationRequest;
import com.example.employee_management.DTO.Response.ProjectMinResponse;
import com.example.employee_management.DTO.Response.ProjectResponse;
import com.example.employee_management.Entity.Project;
import org.mapstruct.Mapper;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface ProjectMapper {
    Project toEntity(ProjectCreationRequest request);

    ProjectMinResponse toProjectMinResponse(Project project);

    ProjectResponse toProjectResponse(Project project);

    List<ProjectMinResponse> toProjectMinResponseList(List<Project> projects);

    List<ProjectResponse> toProjectResponseList(List<Project> projects);
}

