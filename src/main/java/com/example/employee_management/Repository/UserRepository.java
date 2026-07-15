package com.example.employee_management.Repository;

import com.example.employee_management.Entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {
    boolean existsById(UUID id);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    List<User> findAll();

    Optional<User> findById(UUID id);

    Page<User> findByIsDeletedFalse(Pageable pageable);

    Page<User> findByEmailContainingIgnoreCaseOrFullNameContainingIgnoreCaseAndIsDeletedFalse(String email, String fullName, Pageable pageable);

    @Query("""
        SELECT u
        FROM User u
        LEFT JOIN DailySubmit ds ON u.id = ds.employee.id AND ds.date = :targetDate
        WHERE ds.id IS NULL
    """)
    List<User> findEmployeeMissingDailySubmit(@Param("targetDate") LocalDate targetDate);
}

