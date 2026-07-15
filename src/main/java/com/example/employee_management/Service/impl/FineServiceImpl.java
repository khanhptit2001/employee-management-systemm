package com.example.employee_management.Service.impl;

import com.example.employee_management.DTO.Request.FineCreationRequest;
import com.example.employee_management.DTO.Response.FineResponse;
import com.example.employee_management.DTO.Response.PagedResponse;
import com.example.employee_management.Entity.Fine;
import com.example.employee_management.Entity.UnlockRequest;
import com.example.employee_management.Entity.User;
import com.example.employee_management.Enum.ErrorCode;
import com.example.employee_management.Enum.FineStatus;
import com.example.employee_management.Exception.AppException;
import com.example.employee_management.Mapper.FineMapper;
import com.example.employee_management.Repository.FineRepository;
import com.example.employee_management.Repository.UnlockRequestRepository;
import com.example.employee_management.Repository.UserRepository;
import com.example.employee_management.Service.FineService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FineServiceImpl implements FineService {
    private final FineRepository fineRepository;
    private final FineMapper fineMapper;
    private final UserRepository userRepository;
    private final UnlockRequestRepository unlockRequestRepository;

    @Override
    public PagedResponse<FineResponse> getAllFines(int page, int size, String sortBy, String sortDir, String search) {
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Fine> finePage = (search != null && !search.trim().isEmpty())
                ? fineRepository.searchFines(search.trim(), pageable)
                : fineRepository.findAll(pageable);

        return PagedResponse.<FineResponse>builder()
                .content(finePage.getContent().stream().map(this::toResponse).toList())
                .page(finePage.getNumber())
                .size(finePage.getSize())
                .totalElements(finePage.getTotalElements())
                .totalPages(finePage.getTotalPages())
                .last(finePage.isLast())
                .build();
    }

    @Override
    public FineResponse createFine(FineCreationRequest request) {
        User employee = userRepository.findById(request.getEmployeeId())
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        UnlockRequest unlockRequest = unlockRequestRepository.findById(request.getUnlockRequestId())
                .orElseThrow(() -> new AppException(ErrorCode.UNLOCK_REQUEST_NOT_FOUND));
        validateRelation(employee, unlockRequest);
        if (fineRepository.existsByUnlockRequestId(request.getUnlockRequestId())) {
            throw new AppException(ErrorCode.FINE_EXIST);
        }

        Fine fine = Fine.builder()
                .employee(employee)
                .unlockRequest(unlockRequest)
                .amount(request.getAmount())
                .reason(request.getReason())
                .status(request.getStatus() != null ? request.getStatus() : FineStatus.UNPAID)
                .paidAt(resolvePaidAt(request.getStatus(), null))
                .build();

        return toResponse(fineRepository.save(fine));
    }

    @Override
    public FineResponse getFineById(UUID id) {
        Fine fine = fineRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.FINE_NOT_FOUND));
        return toResponse(fine);
    }

    @Override
    public FineResponse updateFine(UUID id, FineCreationRequest request) {
        Fine fine = fineRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.FINE_NOT_FOUND));

        User employee = userRepository.findById(request.getEmployeeId())
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        UnlockRequest unlockRequest = unlockRequestRepository.findById(request.getUnlockRequestId())
                .orElseThrow(() -> new AppException(ErrorCode.UNLOCK_REQUEST_NOT_FOUND));
        validateRelation(employee, unlockRequest);
        if (fineRepository.existsByUnlockRequestIdAndIdNot(request.getUnlockRequestId(), id)) {
            throw new AppException(ErrorCode.FINE_EXIST);
        }

        fine.setEmployee(employee);
        fine.setUnlockRequest(unlockRequest);
        fine.setAmount(request.getAmount());
        fine.setReason(request.getReason());
        fine.setStatus(request.getStatus() != null ? request.getStatus() : fine.getStatus());
        fine.setPaidAt(resolvePaidAt(request.getStatus(), fine.getPaidAt()));

        return toResponse(fineRepository.save(fine));
    }

    @Override
    public FineResponse deleteFine(UUID id) {
        Fine fine = fineRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.FINE_NOT_FOUND));
        fineRepository.delete(fine);
        return toResponse(fine);
    }

    private void validateRelation(User employee, UnlockRequest unlockRequest) {
        if (!unlockRequest.getEmployee().getId().equals(employee.getId())) {
            throw new AppException(ErrorCode.FINE_INVALID_RELATION);
        }
    }

    private LocalDateTime resolvePaidAt(FineStatus requestedStatus, LocalDateTime currentPaidAt) {
        if (requestedStatus == null) {
            return currentPaidAt;
        }
        if (requestedStatus == FineStatus.PAID) {
            return currentPaidAt != null ? currentPaidAt : LocalDateTime.now();
        }
        return null;
    }

    private FineResponse toResponse(Fine fine) {
        FineResponse response = fineMapper.toResponse(fine);
        response.setEmployeeId(fine.getEmployee().getId());
        response.setEmployeeName(fine.getEmployee().getFullName());
        response.setUnlockRequestId(fine.getUnlockRequest().getId());
        return response;
    }
}
