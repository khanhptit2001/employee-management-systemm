package com.example.employee_management.Service;

import com.example.employee_management.DTO.Request.FineCreationRequest;
import com.example.employee_management.DTO.Response.FineResponse;
import com.example.employee_management.DTO.Response.PagedResponse;

import java.util.UUID;

public interface FineService {
    PagedResponse<FineResponse> getAllFines(int page, int size, String sortBy, String sortDir, String search);

    FineResponse createFine(FineCreationRequest request);

    FineResponse getFineById(UUID id);

    FineResponse updateFine(UUID id, FineCreationRequest request);

    FineResponse deleteFine(UUID id);
}
