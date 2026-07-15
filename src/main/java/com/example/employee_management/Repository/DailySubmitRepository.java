package com.example.employee_management.Repository;

import com.example.employee_management.Entity.DailySubmit;
import com.example.employee_management.Enum.SubmitStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import java.util.List;
import java.util.Optional;

@Repository
public interface DailySubmitRepository extends JpaRepository<DailySubmit, UUID> {
    @Query("SELECT SUM(d.hoursWorked) FROM DailySubmit d WHERE d.employee.id=:employeeId AND d.date=:date")
    BigDecimal getHoursWorkedByEmployeeIdAndDate(UUID employeeId, LocalDate date);

    List<DailySubmit>findByEmployeeIdAndDate(UUID employeeId, LocalDate date);

    Optional<DailySubmit> findByIdAndIsDeletedFalse(UUID id);

    @Query("SELECT d FROM DailySubmit d " +
            "LEFT JOIN FETCH d.employee " +
            "LEFT JOIN FETCH d.project " +
            "LEFT JOIN FETCH d.task " +
            "WHERE d.employee.id = :employeeId " +
            "AND d.date BETWEEN :startDate AND :endDate " +
            "AND d.isDeleted = false")
    List<DailySubmit> findWeeklySubmits(
            @Param("employeeId") UUID employeeId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    List<DailySubmit> findByEmployeeIdAndStatusAndDateBetweenAndIsDeletedFalse(
            UUID employeeId,
            SubmitStatus status,
            LocalDate startDate,
            LocalDate endDate
    );
}

