package com.example.employee_management.Entity;

import com.example.employee_management.Enum.PayrollStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "payrolls")
@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor
public class Payroll {
    @Id
    @GeneratedValue
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private User employee;

    @Column(nullable = false)
    private Integer month;

    @Column(nullable = false)
    private Integer year;

    @Column(name = "total_approved_hours", nullable = false, precision = 6, scale = 2)
    private BigDecimal totalApprovedHours;

    @Column(name = "hourly_rate_at_time", nullable = false, precision = 10, scale = 2)
    private BigDecimal hourlyRateAtTime;

    @Column(name = "base_salary_at_time", nullable = false, precision = 15, scale = 2)
    private BigDecimal baseSalaryAtTime;

    @Column(name = "gross_salary", nullable = false, precision = 15, scale = 2)
    private BigDecimal gross_salary;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status")
    private PayrollStatus paymentStatus = PayrollStatus.Unpaid;

    @Column(name = "paid_at")
    private LocalDateTime paidAt;

    @Column(name = "is_deleted")
    private boolean isDeleted = false;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}