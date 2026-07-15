package com.example.employee_management.Service.impl;

import com.example.employee_management.DTO.Request.SalaryLevelRequest;
import com.example.employee_management.DTO.Response.PagedResponse;
import com.example.employee_management.DTO.Response.SalaryLevelResponse;
import com.example.employee_management.Entity.SalaryLevel;
import com.example.employee_management.Enum.ErrorCode;
import com.example.employee_management.Exception.AppException;
import com.example.employee_management.Mapper.SalaryLevelMapper;
import com.example.employee_management.Repository.SalaryLevelRepository;
import com.example.employee_management.Service.SalaryLevelService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SalaryLevelServiceImpl implements SalaryLevelService {
    private final SalaryLevelRepository salaryLevelRepository;
    private final SalaryLevelMapper salaryLevelMapper;

    @Override
    public PagedResponse<SalaryLevelResponse> getAllSalaryLevels(int page, int size, String sortBy, String sortDir, String search) {
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<SalaryLevel> salaryLevelPage = (search != null && !search.trim().isEmpty())
                ? salaryLevelRepository.searchActiveSalaryLevels(search.trim(), pageable)
                : salaryLevelRepository.findByIsDeletedFalse(pageable);

        return PagedResponse.<SalaryLevelResponse>builder()
                .content(salaryLevelPage.getContent().stream().map(salaryLevelMapper::toResponse).toList())
                .page(salaryLevelPage.getNumber())
                .size(salaryLevelPage.getSize())
                .totalElements(salaryLevelPage.getTotalElements())
                .totalPages(salaryLevelPage.getTotalPages())
                .last(salaryLevelPage.isLast())
                .build();
    }

    @Override
    public SalaryLevelResponse createSalaryLevel(SalaryLevelRequest request) {
        if (salaryLevelRepository.existsByLevelNameAndIsDeletedFalse(request.getLevelName())) {
            throw new AppException(ErrorCode.SALARY_LEVEL_EXIST);
        }

        SalaryLevel salaryLevel = salaryLevelMapper.toEntity(request);
        salaryLevel.setBaseSalary(request.getBaseSalary() != null ? request.getBaseSalary() : BigDecimal.ZERO);
        salaryLevel.setDeleted(false);

        return salaryLevelMapper.toResponse(salaryLevelRepository.save(salaryLevel));
    }

    @Override
    public SalaryLevelResponse getSalaryLevelById(UUID id) {
        SalaryLevel salaryLevel = salaryLevelRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new AppException(ErrorCode.SALARY_LEVEL_NOT_FOUND));
        return salaryLevelMapper.toResponse(salaryLevel);
    }

    @Override
    public SalaryLevelResponse updateSalaryLevel(UUID id, SalaryLevelRequest request) {
        SalaryLevel salaryLevel = salaryLevelRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new AppException(ErrorCode.SALARY_LEVEL_NOT_FOUND));

        if (salaryLevelRepository.existsByLevelNameAndIsDeletedFalseAndIdNot(request.getLevelName(), id)) {
            throw new AppException(ErrorCode.SALARY_LEVEL_EXIST);
        }

        salaryLevelMapper.update(salaryLevel, request);
        salaryLevel.setBaseSalary(request.getBaseSalary() != null ? request.getBaseSalary() : BigDecimal.ZERO);
        return salaryLevelMapper.toResponse(salaryLevelRepository.save(salaryLevel));
    }

    @Override
    public SalaryLevelResponse deleteSalaryLevel(UUID id) {
        SalaryLevel salaryLevel = salaryLevelRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new AppException(ErrorCode.SALARY_LEVEL_NOT_FOUND));
        salaryLevel.setDeleted(true);
        return salaryLevelMapper.toResponse(salaryLevelRepository.save(salaryLevel));
    }
}
