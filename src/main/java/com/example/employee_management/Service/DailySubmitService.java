package com.example.employee_management.Service;

import com.example.employee_management.DTO.Request.CreateUploadUrlRequest;
import com.example.employee_management.DTO.Request.DailySubmitCreationRequest;
import com.example.employee_management.DTO.Request.DailySubmitSearchRequest;
import com.example.employee_management.DTO.Request.DailySubmitWeekRequest;
import com.example.employee_management.DTO.Response.CreateUploadUrlResponse;
import com.example.employee_management.DTO.Response.DailySubmitResponse;
import com.example.employee_management.DTO.Response.WeeklyTimeSheetResponse;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface DailySubmitService {
     DailySubmitResponse createSubmit(DailySubmitCreationRequest request);

     List<DailySubmitResponse> getDailySubmitsByEmployeeAndDate(DailySubmitSearchRequest request);

     WeeklyTimeSheetResponse getWeeklyTimeSheet(DailySubmitWeekRequest request);

     DailySubmitResponse updateDailySubmit(UUID dailySubmitId, DailySubmitCreationRequest request);

     DailySubmitResponse deleteDailySubmit(UUID dailySubmitId);
}
