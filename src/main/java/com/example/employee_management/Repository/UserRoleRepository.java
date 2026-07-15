package com.example.employee_management.Repository;

import com.example.employee_management.Entity.UserRole;
import com.example.employee_management.Entity.UserRoleId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface UserRoleRepository extends JpaRepository<UserRole, UserRoleId> {
    boolean existsById(UserRoleId id);

    @Query("""
        select ur
        from UserRole ur
        left join fetch ur.role r
        where ur.user.id = :userId
    """)
    List<UserRole> findAllByUserId(@Param("userId") UUID userId);
}
