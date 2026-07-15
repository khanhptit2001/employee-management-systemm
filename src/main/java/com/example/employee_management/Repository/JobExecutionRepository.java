package com.example.employee_management.Repository;

import com.example.employee_management.Entity.JobExecution;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface JobExecutionRepository extends JpaRepository<JobExecution, UUID> {
    Page<JobExecution> findAllByOrderByStartTimeDesc(Pageable pageable);
    Page<JobExecution> findByJobKeyOrderByStartTimeDesc(String jobKey, Pageable pageable);
}
