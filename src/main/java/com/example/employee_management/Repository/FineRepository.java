package com.example.employee_management.Repository;

import com.example.employee_management.Entity.Fine;
import com.example.employee_management.Enum.FineStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.List;

@Repository
public interface FineRepository extends JpaRepository<Fine, UUID> {
    boolean existsByUnlockRequestId(UUID unlockRequestId);

    boolean existsByUnlockRequestIdAndIdNot(UUID unlockRequestId, UUID id);

    @Query("""
            SELECT f FROM Fine f
            JOIN f.employee e
            WHERE (:search IS NULL OR :search = ''
            OR LOWER(f.reason) LIKE LOWER(CONCAT('%', :search, '%'))
            OR LOWER(e.fullName) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    Page<Fine> searchFines(@Param("search") String search, Pageable pageable);

    List<Fine> findByEmployeeIdAndStatusAndCreatedAtBetween(
            UUID employeeId,
            FineStatus status,
            LocalDateTime start,
            LocalDateTime end
    );
}
