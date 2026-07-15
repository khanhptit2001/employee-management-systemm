package com.example.employee_management.DTO.Response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectMemberAssignmentResponse {
    private ProjectResponse project;
    private List<ProjectMemberUserResponse> members;
}

