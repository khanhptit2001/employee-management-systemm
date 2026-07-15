package com.example.employee_management.Repository;

import com.example.employee_management.Entity.SalaryLevel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SalaryLevelRepository extends JpaRepository<SalaryLevel, UUID> {
    Optional<SalaryLevel> findByLevelNameAndIsDeletedFalse(String levelName);

    boolean existsByLevelNameAndIsDeletedFalse(String levelName);

    @Query("""
            select s from SalaryLevel s
            where s.isDeleted = false
            and (
                :search is null or :search = ''
                or lower(s.levelName) like lower(concat('%', :search, '%'))
                or lower(coalesce(s.description, '')) like lower(concat('%', :search, '%'))
            )
            """)
    Page<SalaryLevel> searchActiveSalaryLevels(@Param("search") String search, Pageable pageable);

    Page<SalaryLevel> findByIsDeletedFalse(Pageable pageable);

    Optional<SalaryLevel> findByIdAndIsDeletedFalse(UUID id);

    boolean existsByLevelNameAndIsDeletedFalseAndIdNot(String levelName, UUID id);
}

