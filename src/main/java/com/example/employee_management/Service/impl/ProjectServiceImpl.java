package com.example.employee_management.Service.impl;

import com.example.employee_management.DTO.Request.AssignUsersToProjectRequest;
import com.example.employee_management.DTO.Request.ProjectCreationRequest;
import com.example.employee_management.DTO.Response.PagedResponse;
import com.example.employee_management.DTO.Response.ProjectMemberAssignmentResponse;
import com.example.employee_management.DTO.Response.ProjectMemberWeeklySubmitResponse;
import com.example.employee_management.DTO.Response.ProjectMemberUserResponse;
import com.example.employee_management.DTO.Response.ProjectResponse;
import com.example.employee_management.DTO.Response.ProjectWithMembersResponse;
import com.example.employee_management.Entity.ProjectMember;
import com.example.employee_management.Entity.User;
import com.example.employee_management.Entity.WeeklySubmit;
import com.example.employee_management.Enum.ErrorCode;
import com.example.employee_management.Enum.SubmitStatus;
import com.example.employee_management.Entity.Project;
import com.example.employee_management.Exception.AppException;
import com.example.employee_management.Mapper.ProjectMapper;
import com.example.employee_management.Repository.ProjectMemberRepository;
import com.example.employee_management.Repository.ProjectRepository;
import com.example.employee_management.Repository.UserRepository;
import com.example.employee_management.Repository.WeeklySubmitRepository;
import com.example.employee_management.Service.AuthService;
import com.example.employee_management.Service.ProjectService;
import com.example.employee_management.Service.UserService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProjectServiceImpl implements ProjectService {
    private final ProjectRepository projectRepository;
    private final ProjectMapper projectMapper;
    private final UserRepository userRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final WeeklySubmitRepository weeklySubmitRepository;
    private final AuthService authService;

    @Override
    public PagedResponse<ProjectWithMembersResponse> getAllProjects(int page, int size, String sortBy, String sortDir, String search) {
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Project> projectPage;
        if (search != null && !search.trim().isEmpty()) {
            projectPage = projectRepository.findByProjectNameContainingIgnoreCaseAndIsDeletedFalse(search.trim(), pageable);
        } else {
            projectPage = projectRepository.findByIsDeletedFalse(pageable);
        }

        List<ProjectWithMembersResponse> content = projectPage.getContent().stream()
                .map(this::buildProjectWithMembersResponse)
                .toList();

        return PagedResponse.<ProjectWithMembersResponse>builder()
                .content(content)
                .page(projectPage.getNumber())
                .size(projectPage.getSize())
                .totalElements(projectPage.getTotalElements())
                .totalPages(projectPage.getTotalPages())
                .last(projectPage.isLast())
                .build();
    }

    @Override
    public ProjectWithMembersResponse getProject(UUID id) {
        Project project = projectRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new AppException(ErrorCode.PROJECT_NOT_FOUND));
        return buildProjectWithMembersResponse(project);
    }

    @Override
    public ProjectResponse createProject(ProjectCreationRequest request) {
        if (projectRepository.existsByProjectName(request.getProjectName())) {
            throw new AppException(ErrorCode.PROJECT_EXIST);
        }
        Project newProject = projectMapper.toEntity(request);
        ProjectResponse projectResponse = projectMapper.toProjectResponse(projectRepository.save(newProject));
        // gan role pm cho nguoi tao
        ProjectMember projectMember = new ProjectMember();
        projectMember.setProject(newProject);
        projectMember.setUser(authService.getCurrentUser());
        projectMember.setRoleInProject("PM");
        projectMemberRepository.save(projectMember);

        return projectResponse;
    }

    @Override
    public ProjectResponse updateProject(UUID id, ProjectCreationRequest request) {
        Project project = projectRepository.findByIdAndIsDeletedFalse(id).orElseThrow(() -> new AppException(ErrorCode.PROJECT_NOT_FOUND));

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

    private ProjectWithMembersResponse buildProjectWithMembersResponse(Project project) {
        List<ProjectMemberUserResponse> members = projectMemberRepository.findByProjectId(project.getId()).stream()
                .map(this::buildAssignProjectMemberResponse)
                .toList();

        return ProjectWithMembersResponse.builder()
                .project(projectMapper.toProjectResponse(project))
                .members(members)
                .build();
    }

    @Override
    @Transactional
    public ProjectMemberAssignmentResponse assignProjectMember(AssignUsersToProjectRequest request) {
        Project project = projectRepository.findByIdAndIsDeletedFalse(request.getProjectId())
                .orElseThrow(() -> new AppException(ErrorCode.PROJECT_NOT_FOUND));
        Set<UUID> ids = request.getUserIds();
        List<User> users = userRepository.findAllById(ids);
        if (users.size() != ids.size()) {
            throw new AppException(ErrorCode.USER_NOT_FOUND);
        }
        List<ProjectMember> existingMembers = projectMemberRepository.findByProjectId(project.getId());
        if (!existingMembers.isEmpty()) {
            projectMemberRepository.deleteAll(existingMembers);
        }
        List<ProjectMember> newProjectMembers = users.stream().map(user -> {
            ProjectMember projectMember = new ProjectMember();
            projectMember.setProject(project);
            projectMember.setUser(user);
            projectMember.setRoleInProject(request.getRoleInProject());
            return projectMember;
        }).toList();
        List<ProjectMember> savedMembers = projectMemberRepository.saveAll(newProjectMembers);
        List<ProjectMemberUserResponse> members = savedMembers.stream()
                .map(this::buildAssignProjectMemberResponse)
                .toList();

        return ProjectMemberAssignmentResponse.builder()
                .project(projectMapper.toProjectResponse(project))
                .members(members)
                .build();
    }

    @Override
    public List<ProjectMemberWeeklySubmitResponse> getProjectMembersWithWeeklySubmitStatus(
            UUID projectId,
            LocalDate weekStartDate,
            LocalDate weekEndDate
    ) {
        validateWeekRange(weekStartDate, weekEndDate);

        Project project = projectRepository.findByIdAndIsDeletedFalse(projectId)
                .orElseThrow(() -> new AppException(ErrorCode.PROJECT_NOT_FOUND));

        List<ProjectMember> members = projectMemberRepository.findByProjectId(project.getId());

        return members.stream()
                .map(member -> buildMemberWeeklySubmitResponse(member, weekStartDate, weekEndDate))
                .toList();
    }

    @Override
    public PagedResponse<com.example.employee_management.DTO.Response.ProjectMinResponse> getProjectsByUser(UUID userId, int page, int size, String sortBy, String sortDir, String search) {
        // ensure user exists
        userRepository.findById(userId).orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        List<ProjectMember> memberships = projectMemberRepository.findByUserId(userId);
        if (memberships.isEmpty()) {
            return PagedResponse.<com.example.employee_management.DTO.Response.ProjectMinResponse>builder()
                    .content(List.of())
                    .page(0)
                    .size(0)
                    .totalElements(0)
                    .totalPages(0)
                    .last(true)
                    .build();
        }

        List<UUID> projectIds = memberships.stream().map(pm -> pm.getProject().getId()).collect(Collectors.toList());

        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Project> projectPage;
        if (search != null && !search.trim().isEmpty()) {
            projectPage = projectRepository.findByIdInAndProjectNameContainingIgnoreCaseAndIsDeletedFalse(projectIds, search.trim(), pageable);
        } else {
            projectPage = projectRepository.findByIdInAndIsDeletedFalse(projectIds, pageable);
        }

        return PagedResponse.<com.example.employee_management.DTO.Response.ProjectMinResponse>builder()
                .content(projectMapper.toProjectMinResponseList(projectPage.getContent()))
                .page(projectPage.getNumber())
                .size(projectPage.getSize())
                .totalElements(projectPage.getTotalElements())
                .totalPages(projectPage.getTotalPages())
                .last(projectPage.isLast())
                .build();
    }

    private void validateWeekRange(LocalDate weekStartDate, LocalDate weekEndDate) {
        if (weekStartDate == null || weekEndDate == null) {
            throw new AppException(ErrorCode.DATE_INVALID);
        }
        if (weekStartDate.isAfter(weekEndDate)) {
            throw new AppException(ErrorCode.DATE_INVALID);
        }
    }

    private ProjectMemberWeeklySubmitResponse buildMemberWeeklySubmitResponse(
            ProjectMember member,
            LocalDate weekStartDate,
            LocalDate weekEndDate
    ) {
        Optional<WeeklySubmit> weeklySubmitOpt = weeklySubmitRepository.findByEmployeeAndWeek(
                member.getUser().getId(),
                weekStartDate,
                weekEndDate
        );

        WeeklySubmit weeklySubmit = weeklySubmitOpt.orElse(null);
        boolean hasSubmitted = weeklySubmitOpt.isPresent();

        return ProjectMemberWeeklySubmitResponse.builder()
                .userId(member.getUser().getId())
                .email(member.getUser().getEmail())
                .username(member.getUser().getUsername())
                .fullName(member.getUser().getFullName())
                .roleInProject(member.getRoleInProject())
                .weeklySubmitId(hasSubmitted ? weeklySubmit.getId() : null)
                .weekStartDate(weekStartDate)
                .weekEndDate(weekEndDate)
                .totalHours(hasSubmitted ? weeklySubmit.getTotalHours() : null)
                .submitStatus(hasSubmitted ? weeklySubmit.getStatus() : null)
                .submittedAt(hasSubmitted ? weeklySubmit.getSubmittedAt() : null)
                .hasSubmitted(hasSubmitted)
                .submitMessage(hasSubmitted ? "Đã nộp weekly submit" : "Chưa nộp weekly submit")
                .build();
    }

    private ProjectMemberUserResponse buildAssignProjectMemberResponse(ProjectMember member) {
        return ProjectMemberUserResponse.builder()
                .userId(member.getUser().getId())
                .email(member.getUser().getEmail())
                .username(member.getUser().getUsername())
                .fullName(member.getUser().getFullName())
                .roleInProject(member.getRoleInProject())
                .createdAt(member.getCreatedAt())
                .updatedAt(member.getUpdatedAt())
                .build();
    }
}

