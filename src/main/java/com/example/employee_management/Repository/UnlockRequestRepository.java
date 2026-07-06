package com.example.employee_management.Repository;

import com.example.employee_management.Entity.UnlockRequest;
import com.example.employee_management.Enum.UnlockStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UnlockRequestRepository extends JpaRepository<UnlockRequest, UUID> {
    List<UnlockRequest> findByStatus(UnlockStatus status);

    Optional<UnlockRequest> findByEmployeeIdAndWeeklySubmitId(UUID employeeId, UUID weeklySubmitId);

    @Query("""
    SELECT COUNT(u) > 0 FROM UnlockRequest u 
    WHERE u.employee.id = :employeeId 
    AND u.weeklySubmit.id = :weeklySubmitId 
    AND u.status = 'APPROVED' 
    AND :now BETWEEN u.openedAt AND u.expiredAt
""")
    boolean hasValidUnlockKey(UUID employeeId, UUID weeklySubmitId, LocalDateTime now);
}
