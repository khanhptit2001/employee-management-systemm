package com.example.employee_management.Service;

import com.example.employee_management.DTO.Request.SalaryLevelRequest;
import com.example.employee_management.DTO.Response.PagedResponse;
import com.example.employee_management.DTO.Response.SalaryLevelResponse;

import java.util.UUID;

public interface SalaryLevelService {
    PagedResponse<SalaryLevelResponse> getAllSalaryLevels(int page, int size, String sortBy, String sortDir, String search);

    SalaryLevelResponse createSalaryLevel(SalaryLevelRequest request);

    SalaryLevelResponse getSalaryLevelById(UUID id);

    SalaryLevelResponse updateSalaryLevel(UUID id, SalaryLevelRequest request);

    SalaryLevelResponse deleteSalaryLevel(UUID id);
}
