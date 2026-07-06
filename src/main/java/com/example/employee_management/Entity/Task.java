package com.example.employee_management.Entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "tasks")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Task extends BaseEntity{

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "task_name", unique = true, nullable = false, length = 100)
    private String taskName; // Coding, Bug Fixing, Meeting...

    @Column(name = "is_active", nullable = false)
    private Boolean active = true;
}
