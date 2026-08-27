package com.example.employee_management.Entity;

import com.example.employee_management.Enum.SubmitStatus;
import com.example.employee_management.Enum.WorkType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "daily_submits")
@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor
public class DailySubmit extends BaseEntity{
    @Id
    @GeneratedValue
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private User employee;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "task_id", nullable = false)
    private Task task;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "weekly_submit_id")
    private WeeklySubmit weeklySubmit;

    @Column(nullable = false)
    private LocalDate date;

    @Column(name = "hours_worked", nullable = false, precision = 4, scale = 2)
    private BigDecimal hoursWorked;

    @Column(name = "work_description")
    private String workDescription;

    @Enumerated(EnumType.STRING)
    @Column(name = "work_type", nullable = false, length = 20)
    private WorkType workType = WorkType.NORMAL;

    @Enumerated(EnumType.STRING)
    private SubmitStatus status = SubmitStatus.NEW;

    @Column(name = "is_deleted")
    private boolean isDeleted = false;

    @OneToMany(mappedBy = "submit", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<SubmitAttachment> attachments = new ArrayList<>();
}
