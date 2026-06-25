package com.example.employee_management.Repository;

import com.example.employee_management.Entity.WeeklySubmit;
import com.example.employee_management.Enum.SubmitStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface WeeklySubmitRepository extends JpaRepository<WeeklySubmit, UUID> {
    List<WeeklySubmit> findByEmployeeIdAndIsDeletedFalse(UUID employeeId);

    List<WeeklySubmit> findByStatusAndIsDeletedFalse(SubmitStatus status);

    Optional<WeeklySubmit> findByIdAndIsDeletedFalse(UUID id);

    List<WeeklySubmit> findByEmployeeIdAndStartDateBetweenAndIsDeletedFalse(UUID employeeId, LocalDate startDate, LocalDate endDate);

    List<WeeklySubmit> findByStartDateBetweenAndIsDeletedFalse(LocalDate startDate, LocalDate endDate);
}

