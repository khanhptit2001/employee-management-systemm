package com.example.employee_management.Service;

import com.example.employee_management.DTO.Request.CreateUploadUrlRequest;
import com.example.employee_management.DTO.Response.CreateUploadUrlResponse;
import com.example.employee_management.DTO.Response.CreateDownloadUrlResponse;

import java.util.UUID;

public interface StorageService {
    CreateUploadUrlResponse createUploadUrl(String folderPrefix, CreateUploadUrlRequest request);

    CreateDownloadUrlResponse createDownloadUrl(UUID attachmentId);
}
