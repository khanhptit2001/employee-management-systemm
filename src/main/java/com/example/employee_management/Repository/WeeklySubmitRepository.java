package com.example.employee_management.Repository;

import com.example.employee_management.Entity.WeeklySubmit;
import com.example.employee_management.Enum.SubmitStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Repository
public interface WeeklySubmitRepository extends JpaRepository<WeeklySubmit, UUID> {
    Optional<WeeklySubmit>findByEmployeeIdAndStartDate(UUID employeeId, LocalDate startDate);

    @Query("SELECT w FROM WeeklySubmit w WHERE w.startDate <= :date AND w.endDate >= :date AND w.employee.id = :employeeId")
    Optional<WeeklySubmit>findByDateAndEmployeeId(
            @Param("date") LocalDate date,
            @Param("employeeId") UUID employeeId
    );

    Optional<WeeklySubmit> findByEmployeeIdAndStartDateAndEndDate(UUID employeeId, LocalDate startDate,  LocalDate endDate);

    @Query("""
    SELECT w
    FROM WeeklySubmit w
    WHERE w.isDeleted = false
    AND w.status != 'NEW'
    """)
    Page<WeeklySubmit> findAllByIsDeletedFalse(Pageable pageable);

    List<WeeklySubmit> findByStatusAndIsDeletedFalse(SubmitStatus status);

    Optional<WeeklySubmit> findByIdAndIsDeletedFalse(UUID id);

    @Query("""
    SELECT w
    FROM WeeklySubmit w
    WHERE w.employee.id = :employeeId
      AND w.startDate = :startDate
      AND w.endDate = :endDate
      AND w.isDeleted = false
    """)
    Optional<WeeklySubmit> findByEmployeeAndWeek(
            @Param("employeeId") UUID employeeId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );
}

