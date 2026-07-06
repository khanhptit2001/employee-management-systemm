package com.example.employee_management.Service;

import com.example.employee_management.DTO.Request.UnlockRequestCreationRequest;
import com.example.employee_management.DTO.Request.UnlockRequestApprovalRequest;
import com.example.employee_management.DTO.Response.PagedResponse;
import com.example.employee_management.DTO.Response.UnlockRequestResponse;

import java.util.UUID;

public interface UnlockService {
    PagedResponse<UnlockRequestResponse> getAllUnlockRequests(int page, int size, String sortBy, String sortDir);

    UnlockRequestResponse createUnlockRequest(UnlockRequestCreationRequest request);

    UnlockRequestResponse getUnlockRequestById(UUID id);

    UnlockRequestResponse updateUnlockRequest(UUID id, UnlockRequestCreationRequest request);

    UnlockRequestResponse approveUnlockRequest(UUID id, UnlockRequestApprovalRequest request);

    UnlockRequestResponse deleteUnlockRequest(UUID id);
}
