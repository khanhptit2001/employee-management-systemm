package com.example.employee_management.Entity;

import com.example.employee_management.Enum.UserStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor
public class User extends BaseEntity{
    @Id
    @GeneratedValue
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "salary_level_id")
    private SalaryLevel salaryLevel;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String password;

    private String username;

    @Column(name = "full_name")
    private String fullName;

    private String phone;

    private String avatar;

    private String position;

    private String idCardNumber;

    private String address;

    private String level;

    private LocalDate birthday;

    @Enumerated(EnumType.STRING)
    private UserStatus status = UserStatus.Active;

    @Column(name = "is_deleted")
    private boolean isDeleted = false;
}