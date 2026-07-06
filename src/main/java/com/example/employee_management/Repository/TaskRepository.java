package com.example.employee_management.Repository;

import com.example.employee_management.Entity.Task;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface TaskRepository extends JpaRepository<Task, UUID> {
    boolean existsByTaskNameIgnoreCase(String taskName);
    Page<Task> findByTaskNameContainingIgnoreCase(String taskName, Pageable pageable);
    Optional<Task> findById(UUID taskId);
    Page<Task> findAll(Pageable pageable);
}
