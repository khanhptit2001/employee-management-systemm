package com.example.employee_management.Entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "cron_system_config")
public class CronSystemConfig extends BaseEntity{
    @Id
    @GeneratedValue
    private UUID id;

    @Column(name = "job_key", nullable = false,  unique = true)
    private String jobKey;

    @Column(name = "cron_expression", nullable = false)
    private String cronExpression;

    @Column(nullable = false)
    private Boolean enabled = true;

    @Column(nullable = false, length = 100)
    private String timezone = "Asia/Ho_Chi_Minh";

    @Column(length = 500)
    private String description;
}
