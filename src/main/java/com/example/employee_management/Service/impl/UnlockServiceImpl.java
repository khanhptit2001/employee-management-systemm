package com.example.employee_management.Service.impl;

import com.example.employee_management.DTO.Request.UnlockRequestCreationRequest;
import com.example.employee_management.DTO.Request.UnlockRequestApprovalRequest;
import com.example.employee_management.DTO.Response.PagedResponse;
import com.example.employee_management.DTO.Response.UnlockRequestResponse;
import com.example.employee_management.Entity.Fine;
import com.example.employee_management.Enum.ErrorCode;
import com.example.employee_management.Enum.FineStatus;
import com.example.employee_management.Enum.SubmitStatus;
import com.example.employee_management.Enum.UnlockStatus;
import com.example.employee_management.Entity.UnlockRequest;
import com.example.employee_management.Entity.User;
import com.example.employee_management.Entity.WeeklySubmit;
import com.example.employee_management.Exception.AppException;
import com.example.employee_management.Mapper.UnlockRequestMapper;
import com.example.employee_management.Repository.FineRepository;
import com.example.employee_management.Repository.UnlockRequestRepository;
import com.example.employee_management.Repository.UserRepository;
import com.example.employee_management.Repository.WeeklySubmitRepository;
import com.example.employee_management.Service.UnlockService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UnlockServiceImpl implements UnlockService {
    private final UnlockRequestRepository unlockRequestRepository;
    private final UnlockRequestMapper unlockRequestMapper;
    private final UserRepository userRepository;
    private final WeeklySubmitRepository weeklySubmitRepository;
    private final FineRepository fineRepository;
    @Override
    public PagedResponse<UnlockRequestResponse> getAllUnlockRequests(int page, int size, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<UnlockRequest> unlockRequestPage = unlockRequestRepository.findAll(pageable);

        return PagedResponse.<UnlockRequestResponse>builder()
                .content(unlockRequestPage.getContent().stream()
                        .map(this::convertToResponse)
                        .toList())
                .page(unlockRequestPage.getNumber())
                .size(unlockRequestPage.getSize())
                .totalElements(unlockRequestPage.getTotalElements())
                .totalPages(unlockRequestPage.getTotalPages())
                .last(unlockRequestPage.isLast())
                .build();
    }

    @Override
    public UnlockRequestResponse createUnlockRequest(UnlockRequestCreationRequest request) {
        // Validate
        User employee = userRepository.findById(request.getEmployeeId())
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        // kiem tra weekly submit co ton tai hay khong, neu khong thi tao moi
        LocalDate startDate = request.getStartDate().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate endDate = request.getEndDate().with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));
        WeeklySubmit weeklySubmit = weeklySubmitRepository.findByEmployeeIdAndStartDate(request.getEmployeeId(), startDate)
                .orElseGet(() -> {
                    WeeklySubmit newWeek = WeeklySubmit.builder()
                            .employee(employee)
                            .startDate(startDate)
                            .endDate(endDate)
                            .status(SubmitStatus.NEW)
                            .totalHours(BigDecimal.ZERO)
                            .build();
                    return weeklySubmitRepository.save(newWeek);
                });
        UnlockRequest unlockRequestExists = unlockRequestRepository.findByEmployeeIdAndWeeklySubmitId(employee.getId(), weeklySubmit.getId())
                .orElse(null);
        if(unlockRequestExists != null) {
            throw new AppException(ErrorCode.UNLOCK_REQUEST_ALREADY_EXISTS);
        }
        UnlockRequest unlockRequest = UnlockRequest.builder()
                .employee(employee)
                .weeklySubmit(weeklySubmit)
                .reason(request.getReason())
                .status(UnlockStatus.PENDING)
                .build();

        return convertToResponse(unlockRequestRepository.save(unlockRequest));
    }

    @Override
    public UnlockRequestResponse getUnlockRequestById(UUID id) {
        UnlockRequest unlockRequest = unlockRequestRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.UNLOCK_REQUEST_NOT_FOUND));
        return convertToResponse(unlockRequest);
    }

    @Override
    public UnlockRequestResponse updateUnlockRequest(UUID id, UnlockRequestCreationRequest request) {
        UnlockRequest unlockRequest = unlockRequestRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.UNLOCK_REQUEST_NOT_FOUND));

        // Only allow update if status is PENDING
        if (!unlockRequest.getStatus().equals(UnlockStatus.PENDING)) {
            throw new AppException(ErrorCode.INVALID_KEY);
        }

        // Validate employee exists
        User employee = userRepository.findById(request.getEmployeeId())
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        // Validate weekly submit exists
        WeeklySubmit weeklySubmit = weeklySubmitRepository.findByEmployeeIdAndStartDateAndEndDate(request.getEmployeeId(), request.getStartDate(), request.getEndDate())
                .orElseThrow(() -> new AppException(ErrorCode.WEEKLY_SUBMIT_NOT_FOUND));

        unlockRequest.setEmployee(employee);
        unlockRequest.setWeeklySubmit(weeklySubmit);
        unlockRequest.setReason(request.getReason());

        return convertToResponse(unlockRequestRepository.save(unlockRequest));
    }

    @Override
    public UnlockRequestResponse approveUnlockRequest(UUID id, UnlockRequestApprovalRequest request) {
        UnlockRequest unlockRequest = unlockRequestRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.UNLOCK_REQUEST_NOT_FOUND));

        // Get current user (approver)
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getName() == null) {
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }
        User approver = userRepository.findById(UUID.fromString(authentication.getName()))
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        if (request.getApproved()) {
            unlockRequest.setStatus(UnlockStatus.APPROVED);
            unlockRequest.setApprover(approver);
            unlockRequest.setOpenedAt(LocalDateTime.now());
            // Set expiration to 24 hours from now
            unlockRequest.setExpiredAt(LocalDateTime.now().plusHours(24));
        } else {
            unlockRequest.setStatus(UnlockStatus.REJECTED);
            unlockRequest.setApprover(approver);
            unlockRequest.setRejectReason(request.getRejectReason());
        }
        // chuyen weeklySubmit thanh NEW
        WeeklySubmit weeklySubmit = unlockRequest.getWeeklySubmit();
        weeklySubmit.setStatus(SubmitStatus.NEW);
        weeklySubmitRepository.save(weeklySubmit);
        unlockRequest.setWeeklySubmit(weeklySubmit);
        // them ban ghi phat de cuoi thang tru luong
        BigDecimal fineAmount = new BigDecimal("50000");
        Fine fine = Fine.builder()
                .employee(unlockRequest.getEmployee())
                .unlockRequest(unlockRequest)
                .amount(fineAmount)
                .reason("Phạt nộp muộn Timesheet tuần từ ngày " + unlockRequest.getWeeklySubmit().getStartDate())
                .status(FineStatus.UNPAID)
                .build();
        fineRepository.save(fine);
        return convertToResponse(unlockRequestRepository.save(unlockRequest));
    }

    @Override
    public UnlockRequestResponse deleteUnlockRequest(UUID id) {
        UnlockRequest unlockRequest = unlockRequestRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.UNLOCK_REQUEST_NOT_FOUND));

        // Only allow deletion if status is PENDING or REJECTED
        if (unlockRequest.getStatus().equals(UnlockStatus.APPROVED)) {
            throw new AppException(ErrorCode.INVALID_KEY);
        }

        unlockRequestRepository.delete(unlockRequest);
        return convertToResponse(unlockRequest);
    }

    private UnlockRequestResponse convertToResponse(UnlockRequest entity) {
        UnlockRequestResponse response = unlockRequestMapper.toResponse(entity);
        response.setEmployeeId(entity.getEmployee().getId());
        response.setEmployeeName(entity.getEmployee().getFullName());
        if (entity.getApprover() != null) {
            response.setApproverId(entity.getApprover().getId());
            response.setApproverName(entity.getApprover().getFullName());
        }
        return response;
    }
}



