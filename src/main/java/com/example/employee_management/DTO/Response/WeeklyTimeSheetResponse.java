package com.example.employee_management.DTO.Response;

import com.example.employee_management.Enum.SubmitStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WeeklyTimeSheetResponse {
    private BigDecimal totalHoursOfWeek;

    private SubmitStatus status;

    private Map<LocalDate, BigDecimal> dailyTotalHours;

    private Map<LocalDate, List<DailySubmitResponse>> dailyDetails;
}
