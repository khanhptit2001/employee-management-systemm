package com.example.employee_management.Entity;

import com.example.employee_management.Enum.UnlockStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "unlock_requests")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UnlockRequest extends BaseEntity {

    @Id
    @GeneratedValue
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private User employee;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "weekly_submit_id", nullable = false)
    private WeeklySubmit weeklySubmit;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approver_id")
    private User approver;

    @Column(nullable = false, length = 500)
    private String reason;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private UnlockStatus status = UnlockStatus.PENDING;

    @Column(name = "reject_reason")
    private String rejectReason;

    @Column(name = "opened_at")
    private LocalDateTime openedAt;

    @Column(name = "expired_at")
    private LocalDateTime expiredAt;
}
