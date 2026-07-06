package com.example.employee_management.Repository;

import com.example.employee_management.Entity.Permission;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PermissionRepository extends JpaRepository<Permission, UUID> {
    Optional<Permission> findByName(String name);
    boolean existsByName(String name);

    @Query("""
            SELECT p FROM Permission p
            JOIN RolePermission rp ON p.id = rp.permission.id
            WHERE rp.role.id = :roleId
        """)
    List<Permission> findAllByRoleId(UUID roleId);
    Page<Permission> findByNameContainingIgnoreCase(String name, Pageable pageable);
}

