package com.example.employee_management.Entity;

import com.example.employee_management.Enum.FineStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "fines")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Fine extends BaseEntity {

    @Id
    @GeneratedValue
    private UUID id;

    // Liên kết đến nhân viên bị phạt
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private User employee;

    // Liên kết đến đơn unlock nguồn gốc của khoản phạt này
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "unlock_request_id", nullable = false)
    private UnlockRequest unlockRequest;

    // Sử dụng BigDecimal cho tiền tệ để tránh sai số
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, length = 500)
    private String reason; // Ví dụ: "Phạt nộp muộn Timesheet tuần..."

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private FineStatus status = FineStatus.UNPAID; // UNPAID, PAID

    @Column(name = "paid_at")
    private LocalDateTime paidAt;
}
