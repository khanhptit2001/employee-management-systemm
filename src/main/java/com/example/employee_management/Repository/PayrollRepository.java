package com.example.employee_management.Repository;

import com.example.employee_management.Entity.Payroll;
import com.example.employee_management.Enum.PayrollStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PayrollRepository extends JpaRepository<Payroll, UUID> {
    @Query("""
        SELECT p
        from Payroll p
        where p.employee.id = :employeeId and p.isDeleted = false
    """)
    List<Payroll> findByEmployeeIdAndIsDeletedFalse(UUID employeeId);

    Optional<Payroll> findByEmployeeIdAndMonthAndYearAndIsDeletedFalse(UUID employeeId, Integer month, Integer year);

    List<Payroll> findByPaymentStatusAndIsDeletedFalse(PayrollStatus paymentStatus);

    Page<Payroll> findByMonthAndYearAndIsDeletedFalse(Integer month, Integer year, Pageable pageable);

    Page<Payroll> findByIsDeletedFalse(Pageable pageable);

    Optional<Payroll> findByIdAndIsDeletedFalse(UUID id);

    boolean existsByEmployeeIdAndMonthAndYearAndIsDeletedFalse(UUID employeeId, Integer month, Integer year);
}

