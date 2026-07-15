package com.example.employee_management.Repository;

import com.example.employee_management.Entity.Project;
import com.example.employee_management.Enum.ProjectStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProjectRepository extends JpaRepository<Project, UUID> {
    List<Project> findByIsDeletedFalse();

    Page<Project> findByIsDeletedFalse(Pageable pageable);

    Optional<Project> findByIdAndIsDeletedFalse(UUID id);

    List<Project> findByStatusAndIsDeletedFalse(ProjectStatus status);

    Page<Project> findByProjectNameContainingIgnoreCaseAndIsDeletedFalse(String projectName, Pageable pageable);

    Page<Project> findByIdInAndIsDeletedFalse(List<UUID> ids, Pageable pageable);

    Page<Project> findByIdInAndProjectNameContainingIgnoreCaseAndIsDeletedFalse(List<UUID> ids, String projectName, Pageable pageable);

    List<Project> findByProjectNameContainingIgnoreCaseAndIsDeletedFalse(String projectName);

    boolean existsByProjectName(String projectName);
}

