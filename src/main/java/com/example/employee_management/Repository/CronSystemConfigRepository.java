package com.example.employee_management.Repository;

import com.example.employee_management.Entity.CronSystemConfig;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface CronSystemConfigRepository extends JpaRepository<CronSystemConfig, UUID> {
    Optional<CronSystemConfig> findByJobKey(String jobKey);
}
