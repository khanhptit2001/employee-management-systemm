package com.example.employee_management.Controller;

import com.example.employee_management.DTO.Request.CreateUploadUrlRequest;
import com.example.employee_management.DTO.Response.ApiResponse;
import com.example.employee_management.DTO.Response.CreateDownloadUrlResponse;
import com.example.employee_management.Service.StorageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/uploads")
@RequiredArgsConstructor
public class UploadS3Controller {
    private final StorageService storageService;

    @PostMapping("/daily-submit")
    public ResponseEntity<ApiResponse<?>> createDailySubmitUploadUrl(
            @Valid @RequestBody CreateUploadUrlRequest request
    ) {
        return ResponseEntity.ok(
                ApiResponse.success(
                        200,
                        storageService.createUploadUrl("daily-submits", request),
                        "Tạo presigned URL upload file thành công"
                )
        );
    }

    @PostMapping("/attachments/{attachmentId}/download-url")
    public ResponseEntity<ApiResponse<?>> createAttachmentDownloadUrl(
            @PathVariable String attachmentId
    ) {
        return ResponseEntity.ok(
                ApiResponse.success(
                        200,
                        storageService.createDownloadUrl(java.util.UUID.fromString(attachmentId)),
                        "Tạo presigned URL download file thành công"
                )
        );
    }
}
