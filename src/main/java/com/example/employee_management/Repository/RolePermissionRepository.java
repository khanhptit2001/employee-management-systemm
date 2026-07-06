package com.example.employee_management.Repository;

import com.example.employee_management.Entity.RolePermission;
import com.example.employee_management.Entity.RolePermissionId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface RolePermissionRepository extends JpaRepository<RolePermission, RolePermissionId > {
    RolePermission findByRoleId(UUID roleId);

    List<RolePermission> findAllByRoleId(UUID roleId);
}
