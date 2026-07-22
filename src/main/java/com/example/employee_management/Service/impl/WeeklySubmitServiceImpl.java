package com.example.employee_management.Service.impl;

import com.example.employee_management.DTO.Request.*;
import com.example.employee_management.DTO.Response.PagedResponse;
import com.example.employee_management.DTO.Response.WeeklySubmitResponse;
import com.example.employee_management.Entity.DailySubmit;
import com.example.employee_management.Entity.User;
import com.example.employee_management.Entity.WeeklySubmit;
import com.example.employee_management.Enum.ErrorCode;
import com.example.employee_management.Enum.SubmitStatus;
import com.example.employee_management.Event.SendEmailEvent;
import com.example.employee_management.Exception.AppException;
import com.example.employee_management.Mapper.WeeklySubmitMapper;
import com.example.employee_management.Repository.DailySubmitRepository;
import com.example.employee_management.Repository.UnlockRequestRepository;
import com.example.employee_management.Repository.UserRepository;
import com.example.employee_management.Repository.WeeklySubmitRepository;
import com.example.employee_management.Service.WeeklySubmitService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WeeklySubmitServiceImpl implements WeeklySubmitService {
    private final UserRepository userRepository;
    private final DailySubmitRepository dailySubmitRepository;
    private final WeeklySubmitRepository weeklySubmitRepository;
    private final WeeklySubmitMapper weeklySubmitMapper;
    private final UnlockRequestRepository unlockRequestRepository;
    private final ApplicationEventPublisher eventPublisher;
    @Override
    public WeeklySubmitResponse submitWeek(WeeklySubmitRequest request) {
        WeeklySubmit weeklySubmitExist = weeklySubmitRepository.findByEmployeeIdAndStartDateAndEndDate(request.getEmployeeId(), request.getStartDate(), request.getEndDate())
                .orElseThrow(() -> new AppException(ErrorCode.DAILY_SUBMIT_REQUIRED));
        // chan khi bi qua thoi gian submit
        if (LocalDate.now().isAfter(weeklySubmitExist.getEndDate())) {
            boolean hasValidKey = unlockRequestRepository.hasValidUnlockKey(request.getEmployeeId(), weeklySubmitExist.getId(), LocalDateTime.now());
            if (!hasValidKey) {
                throw new AppException(ErrorCode.UNLOCK_KEY_NOT_FOUND);
            }
        }
        // Validate input
        if (request.getStartDate().isAfter(request.getEndDate())) {
            throw new AppException(ErrorCode.DATE_INVALID);
        }
        User employee = userRepository.findById(request.getEmployeeId())
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        // Calculate total hours from daily submits in the week and chage dailySubmit status
        List<DailySubmit> dailySubmitList = dailySubmitRepository.findWeeklySubmits(
                request.getEmployeeId(),
                request.getStartDate(),
                request.getEndDate()
        );
        BigDecimal totalHours = dailySubmitList.stream()
                .map(DailySubmit::getHoursWorked)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        dailySubmitList.forEach(dailySubmit -> {;
            if(dailySubmit.getStatus() == SubmitStatus.NEW || dailySubmit.getStatus() == SubmitStatus.REJECTED) {
                dailySubmit.setStatus(SubmitStatus.PENDING);
                dailySubmitRepository.save(dailySubmit);
            }
        });

        // Update weekly submit
        weeklySubmitExist.setTotalHours(totalHours);
        weeklySubmitExist.setSubmittedAt(LocalDateTime.now());
        weeklySubmitExist.setStatus(SubmitStatus.PENDING);
        weeklySubmitRepository.save(weeklySubmitExist);
        // Map to response and return
        return weeklySubmitMapper.toWeeklySubmitResponse(weeklySubmitExist);
    }

    @Override
    public PagedResponse<WeeklySubmitResponse> getAllWeeklySubmits(int page, int size, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name())
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<WeeklySubmit> weeklySubmitPage = weeklySubmitRepository.findAllByIsDeletedFalse(pageable);

        return PagedResponse.<WeeklySubmitResponse>builder()
                .content(weeklySubmitMapper.toWeeklySubmitResponseList(weeklySubmitPage.getContent()))
                .page(weeklySubmitPage.getNumber())
                .size(weeklySubmitPage.getSize())
                .totalElements(weeklySubmitPage.getTotalElements())
                .totalPages(weeklySubmitPage.getTotalPages())
                .last(weeklySubmitPage.isLast())
                .build();
    }

    @Override
    public WeeklySubmitResponse getWeeklySubmit(UUID id) {
        WeeklySubmit weeklySubmit = weeklySubmitRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new AppException(ErrorCode.WEEKLY_SUBMIT_NOT_FOUND));
        return weeklySubmitMapper.toWeeklySubmitResponse(weeklySubmit);
    }

    @Override
    public WeeklySubmitResponse updateWeeklySubmit(UUID id, WeeklySubmitUpdateRequest request) {
        WeeklySubmit weeklySubmit = weeklySubmitRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new AppException(ErrorCode.WEEKLY_SUBMIT_NOT_FOUND));

        if (weeklySubmit.getStatus() == SubmitStatus.APPROVED) {
            throw new AppException(ErrorCode.INVALID_KEY);
        }

        if (request.getStartDate().isAfter(request.getEndDate())) {
            throw new AppException(ErrorCode.DATE_INVALID);
        }

        User employee = userRepository.findById(request.getEmployeeId())
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        weeklySubmit.setEmployee(employee);
        weeklySubmit.setStartDate(request.getStartDate());
        weeklySubmit.setEndDate(request.getEndDate());
        weeklySubmit.setTotalHours(request.getTotalHours());
        weeklySubmit.setPmComment(request.getPmComment());
        weeklySubmit.setStatus(SubmitStatus.PENDING);
        weeklySubmit.setApprovedBy(null);
        weeklySubmit.setApprovedAt(null);

        return weeklySubmitMapper.toWeeklySubmitResponse(weeklySubmitRepository.save(weeklySubmit));
    }

    @Override
    public WeeklySubmitResponse deleteWeeklySubmit(UUID id) {
        WeeklySubmit weeklySubmit = weeklySubmitRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new AppException(ErrorCode.WEEKLY_SUBMIT_NOT_FOUND));

        if (weeklySubmit.getStatus() == SubmitStatus.APPROVED) {
            throw new AppException(ErrorCode.INVALID_KEY);
        }

        weeklySubmit.setDeleted(true);
        weeklySubmitRepository.save(weeklySubmit);
        return weeklySubmitMapper.toWeeklySubmitResponse(weeklySubmit);
    }

    @Override
    @Transactional
    public WeeklySubmitResponse approveWeeklySubmit(UUID id) {
        // validate
        WeeklySubmit weeklySubmit = weeklySubmitRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new AppException(ErrorCode.WEEKLY_SUBMIT_NOT_FOUND));
        if (weeklySubmit.getStatus() != SubmitStatus.PENDING) {
            throw new AppException(ErrorCode.INVALID_KEY);
        }
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getName() == null) {
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }
        User approver = userRepository.findById(UUID.fromString(authentication.getName()))
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        weeklySubmit.setStatus(SubmitStatus.APPROVED);
        weeklySubmit.setApprovedBy(approver);
        weeklySubmit.setApprovedAt(LocalDateTime.now());
        // change dailySubmit status to approve
        List<DailySubmit> dailySubmitList = dailySubmitRepository.findWeeklySubmits(
                weeklySubmit.getEmployee().getId(),
                weeklySubmit.getStartDate(),
                weeklySubmit.getEndDate()
        );
        dailySubmitList.forEach(dailySubmit -> {
            if(dailySubmit.getStatus() == SubmitStatus.PENDING) {
                dailySubmit.setStatus(SubmitStatus.APPROVED);
            }
        });
        return weeklySubmitMapper.toWeeklySubmitResponse(weeklySubmitRepository.save(weeklySubmit));
    }

    @Override
    @Transactional
    public WeeklySubmitResponse rejectWeeklySubmit(UUID id, WeeklySubmitRejectRequest request) {
        // validate
        WeeklySubmit weeklySubmit = weeklySubmitRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new AppException(ErrorCode.WEEKLY_SUBMIT_NOT_FOUND));
        if (weeklySubmit.getStatus() != SubmitStatus.PENDING) {
            throw new AppException(ErrorCode.INVALID_KEY);
        }
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getName() == null) {
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }
        User approver = userRepository.findById(UUID.fromString(authentication.getName()))
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        weeklySubmit.setStatus(SubmitStatus.REJECTED);
        weeklySubmit.setApprovedBy(approver);
        weeklySubmit.setApprovedAt(LocalDateTime.now());
        weeklySubmit.setPmComment(request.getReason());
        // change dailySubmit status to approve
        List<DailySubmit> dailySubmitList = dailySubmitRepository.findWeeklySubmits(
                weeklySubmit.getEmployee().getId(),
                weeklySubmit.getStartDate(),
                weeklySubmit.getEndDate()
        );
        dailySubmitList.forEach(dailySubmit -> {
            if(dailySubmit.getStatus() == SubmitStatus.PENDING) {
                dailySubmit.setStatus(SubmitStatus.REJECTED);
            }
        });
        return weeklySubmitMapper.toWeeklySubmitResponse(weeklySubmitRepository.save(weeklySubmit));
    }

    @Override
    public void remindWeeklySubmit(WeeklyRemindRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        String email = user.getEmail();
        Context context = new Context();

        context.setVariable(
                "name",
                user.getFullName() != null && !user.getFullName().isBlank()
                        ? user.getFullName()
                        : user.getEmail().substring(0, user.getEmail().indexOf("@")));

        context.setVariable(
                "submitLink",
                "http://localhost:3001/#/employee/daily-report");
        context.setVariable("email", email);
        context.setVariable("weekLabel", request.getWeekStartDate() + " to " + request.getWeekEndDate());

        EmailRequest requestEmail =
                EmailRequest.builder()
                        .to(user.getEmail())
                        .subject("Weekly Reminder")
                        .template("email/remind-weekly")
                        .context(context)
                        .build();

        SendEmailEvent event = new SendEmailEvent(requestEmail);
        eventPublisher.publishEvent(event);
    }
}
