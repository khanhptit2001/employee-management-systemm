package com.example.employee_management.Repository;

import com.example.employee_management.Entity.SalaryLevel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SalaryLevelRepository extends JpaRepository<SalaryLevel, UUID> {
    Optional<SalaryLevel> findByLevelName(String levelName);

    List<SalaryLevel> findByIsDeletedFalse();

    Optional<SalaryLevel> findByIdAndIsDeletedFalse(UUID id);
}

