package com.example.employee_management.Entity;

import com.example.employee_management.Enum.PayrollStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Builder.Default;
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
public class Payroll extends BaseEntity {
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
    private BigDecimal grossSalary;

    @Column(name = "total_fines", precision = 15, scale = 2)
    @Default
    private BigDecimal totalFines = BigDecimal.ZERO;

    @Column(name = "net_salary", precision = 15, scale = 2)
    private BigDecimal netSalary;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status")
    @Default
    private PayrollStatus paymentStatus = PayrollStatus.Unpaid;

    @Column(name = "paid_at")
    private LocalDateTime paidAt;

    @Column(name = "is_deleted")
    @Default
    private boolean isDeleted = false;
}
