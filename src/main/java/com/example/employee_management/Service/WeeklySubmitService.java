package com.example.employee_management.Service;

import com.example.employee_management.DTO.Request.WeeklyRemindRequest;
import com.example.employee_management.DTO.Request.WeeklySubmitRequest;
import com.example.employee_management.DTO.Request.WeeklySubmitUpdateRequest;
import com.example.employee_management.DTO.Request.WeeklySubmitRejectRequest;
import com.example.employee_management.DTO.Response.PagedResponse;
import com.example.employee_management.DTO.Response.WeeklySubmitResponse;

import java.util.UUID;

public interface WeeklySubmitService {
    WeeklySubmitResponse submitWeek(WeeklySubmitRequest request);
    PagedResponse<WeeklySubmitResponse> getAllWeeklySubmits(int page, int size, String sortBy, String sortDir);
    WeeklySubmitResponse getWeeklySubmit(UUID id);
    WeeklySubmitResponse updateWeeklySubmit(UUID id, WeeklySubmitUpdateRequest request);
    WeeklySubmitResponse deleteWeeklySubmit(UUID id);
    WeeklySubmitResponse approveWeeklySubmit(UUID id);
    WeeklySubmitResponse rejectWeeklySubmit(UUID id, WeeklySubmitRejectRequest request);
    void remindWeeklySubmit(WeeklyRemindRequest request);
}
