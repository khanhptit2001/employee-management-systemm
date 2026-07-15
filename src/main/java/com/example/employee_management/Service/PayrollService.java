package com.example.employee_management.Service;

import com.example.employee_management.DTO.Request.PayrollRequest;
import com.example.employee_management.DTO.Response.PagedResponse;
import com.example.employee_management.DTO.Response.PayrollResponse;
import com.example.employee_management.Enum.PayrollStatus;

import java.util.UUID;

public interface PayrollService {
    PagedResponse<PayrollResponse> getAllPayrolls(int page, int size, String sortBy, String sortDir, Integer month, Integer year);

    PayrollResponse createPayroll(PayrollRequest request);

    PayrollResponse getPayrollById(UUID id);

    PayrollResponse updatePayroll(UUID id, PayrollRequest request);

    PayrollResponse changePayrollStatus(UUID id, PayrollStatus status);

    PayrollResponse deletePayroll(UUID id);
}
