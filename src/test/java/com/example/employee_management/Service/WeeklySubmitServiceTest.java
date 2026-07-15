package com.example.employee_management.Service;

import com.example.employee_management.DTO.Request.WeeklySubmitRequest;
import com.example.employee_management.DTO.Response.WeeklySubmitResponse;
import com.example.employee_management.Entity.DailySubmit;
import com.example.employee_management.Entity.UnlockRequest;
import com.example.employee_management.Entity.User;
import com.example.employee_management.Entity.WeeklySubmit;
import com.example.employee_management.Enum.ErrorCode;
import com.example.employee_management.Enum.SubmitStatus;
import com.example.employee_management.Exception.AppException;
import com.example.employee_management.Mapper.WeeklySubmitMapper;
import com.example.employee_management.Repository.DailySubmitRepository;
import com.example.employee_management.Repository.UnlockRequestRepository;
import com.example.employee_management.Repository.UserRepository;
import com.example.employee_management.Repository.WeeklySubmitRepository;
import com.example.employee_management.Service.impl.WeeklySubmitServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class WeeklySubmitServiceTest {
    @Mock
    private WeeklySubmitRepository weeklySubmitRepository;

    @Mock
    private UnlockRequestRepository unlockRequestRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private DailySubmitRepository dailySubmitRepository;

    @Mock
    private WeeklySubmitMapper weeklySubmitMapper;

    @InjectMocks
    private WeeklySubmitServiceImpl weeklySubmitService;


    @Test
    void submitWeek_shouldSubmitSuccessfully_whenBeforeDeadline() {
        // Arrange
        UUID employeeId = UUID.randomUUID();
        LocalDate startDate = LocalDate.of(2026, 7, 7);
        LocalDate endDate = LocalDate.of(2026, 7, 14);

        WeeklySubmitRequest request = createRequest(employeeId, startDate, endDate);

        WeeklySubmit weeklySubmit = createWeeklySubmit(LocalDate.now().plusDays(1));

        User employee = createEmployee(employeeId);

        DailySubmit monday = createDailySubmit("8", SubmitStatus.NEW);

        DailySubmit tuesday = createDailySubmit("7.5", SubmitStatus.REJECTED);

        List<DailySubmit> dailySubmitList = List.of(monday, tuesday);

        WeeklySubmitResponse response = createResponse();

        when(
                weeklySubmitRepository.findByEmployeeIdAndStartDateAndEndDate(
                        employeeId,
                        startDate,
                        endDate
                )
        ).thenReturn(Optional.of(weeklySubmit));

        when(userRepository.findById(employeeId))
                .thenReturn(Optional.of(employee));

        when(
                dailySubmitRepository.findWeeklySubmits(
                        employeeId,
                        startDate,
                        endDate
                )
        ).thenReturn(dailySubmitList);

        when(
                weeklySubmitMapper.toWeeklySubmitResponse(weeklySubmit)
        ).thenReturn(response);

        // Act
        WeeklySubmitResponse result = weeklySubmitService.submitWeek(request);

        // Assert
        assertNotNull(result);

        assertEquals(
                new BigDecimal("15.5"),
                weeklySubmit.getTotalHours()
        );

        assertEquals(
                SubmitStatus.PENDING,
                weeklySubmit.getStatus()
        );

        assertEquals(
                SubmitStatus.PENDING,
                monday.getStatus()
        );

        assertEquals(
                SubmitStatus.PENDING,
                tuesday.getStatus()
        );

        verify(weeklySubmitRepository)
                .save(weeklySubmit);

        verify(dailySubmitRepository)
                .save(monday);

        verify(dailySubmitRepository)
                .save(tuesday);

        verify(weeklySubmitMapper)
                .toWeeklySubmitResponse(weeklySubmit);

    }

    @Test
    void submitWeek_shouldSubmitSuccessfully_whenAfterDeadline() {
        // Arrange
        UUID employeeId = UUID.randomUUID();
        LocalDate startDate = LocalDate.of(2026, 7, 7);
        LocalDate endDate = LocalDate.of(2026, 7, 14);

        WeeklySubmitRequest request =
                createRequest(employeeId, startDate, endDate);

        WeeklySubmit weeklySubmit =
                createWeeklySubmit(LocalDate.now().minusDays(1));


        User employee = createEmployee(employeeId);

        DailySubmit monday =
                createDailySubmit("8", SubmitStatus.NEW);

        DailySubmit tuesday =
                createDailySubmit("7.5", SubmitStatus.REJECTED);

        List<DailySubmit> dailySubmitList = List.of(monday, tuesday);

        WeeklySubmitResponse response =
                createResponse();

        when(
                weeklySubmitRepository.findByEmployeeIdAndStartDateAndEndDate(
                        employeeId,
                        startDate,
                        endDate
                )
        ).thenReturn(Optional.of(weeklySubmit));

        when(userRepository.findById(employeeId))
                .thenReturn(Optional.of(employee));

        when(
                dailySubmitRepository.findWeeklySubmits(
                        employeeId,
                        startDate,
                        endDate
                )
        ).thenReturn(dailySubmitList);

        when(
                weeklySubmitMapper.toWeeklySubmitResponse(weeklySubmit)
        ).thenReturn(response);

        when(unlockRequestRepository.hasValidUnlockKey(
                eq(employeeId),
                eq(weeklySubmit.getId()),
                any(LocalDateTime.class)
        )).thenReturn(true);
        // Act
        WeeklySubmitResponse result = weeklySubmitService.submitWeek(request);

        // Assert
        assertNotNull(result);

        assertEquals(
                new BigDecimal("15.5"),
                weeklySubmit.getTotalHours()
        );

        assertEquals(
                SubmitStatus.PENDING,
                weeklySubmit.getStatus()
        );

        assertEquals(
                SubmitStatus.PENDING,
                monday.getStatus()
        );

        assertEquals(
                SubmitStatus.PENDING,
                tuesday.getStatus()
        );

        verify(weeklySubmitRepository)
                .save(weeklySubmit);

        verify(dailySubmitRepository)
                .save(monday);

        verify(dailySubmitRepository)
                .save(tuesday);

        verify(weeklySubmitMapper)
                .toWeeklySubmitResponse(weeklySubmit);

    }

    @Test
    void submitWeek_shouldThrowUnlockKeyNotFoundException_whenAfterDeadlineAndNoValidUnlockKey() {
        // Arrange
        UUID employeeId = UUID.randomUUID();
        LocalDate startDate = LocalDate.of(2026, 7, 7);
        LocalDate endDate = LocalDate.of(2026, 7, 14);

        WeeklySubmitRequest request = createRequest(employeeId, startDate, endDate);

        WeeklySubmit weeklySubmit = createWeeklySubmit(LocalDate.now().minusDays(1));

        User employee = createEmployee(employeeId);

        DailySubmit monday = createDailySubmit("8", SubmitStatus.NEW);

        DailySubmit tuesday = createDailySubmit("7.5", SubmitStatus.REJECTED);

        List<DailySubmit> dailySubmitList = List.of(monday, tuesday);

        WeeklySubmitResponse response = createResponse();

        when(
                weeklySubmitRepository.findByEmployeeIdAndStartDateAndEndDate(
                        employeeId,
                        startDate,
                        endDate
                )
        ).thenReturn(Optional.of(weeklySubmit));

        when(unlockRequestRepository.hasValidUnlockKey(
                eq(employeeId),
                eq(weeklySubmit.getId()),
                any(LocalDateTime.class)
        )).thenReturn(false);
        // Act
        AppException exception = assertThrows(AppException.class, () -> {
            weeklySubmitService.submitWeek(request);
        });

        // Assert
        assertEquals(
                ErrorCode.UNLOCK_KEY_NOT_FOUND,
                exception.getErrorCode()
        );
    }

    private WeeklySubmitRequest createRequest(
            UUID employeeId,
            LocalDate startDate,
            LocalDate endDate
    ) {
        return WeeklySubmitRequest.builder()
                .employeeId(employeeId)
                .startDate(startDate)
                .endDate(endDate)
                .build();
    }

    private WeeklySubmit createWeeklySubmit(LocalDate  date) {
        return WeeklySubmit.builder()
                .id(UUID.randomUUID())
                .status(SubmitStatus.NEW)
                .endDate(date)
                .build();
    }

    private User createEmployee(UUID employeeId) {
        return User.builder()
                .id(employeeId)
                .fullName("Hung")
                .build();
    }

    private DailySubmit createDailySubmit(
            String hoursWorked,
            SubmitStatus status
    ) {
        return DailySubmit.builder()
                .hoursWorked(new BigDecimal(hoursWorked))
                .status(status)
                .build();
    }

    private WeeklySubmitResponse createResponse() {
        return WeeklySubmitResponse.builder()
                .status(SubmitStatus.PENDING)
                .build();
    }
}
