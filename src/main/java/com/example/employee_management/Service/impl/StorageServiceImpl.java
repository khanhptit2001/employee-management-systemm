package com.example.employee_management.Service.impl;

import com.example.employee_management.Common.utils.S3KeyGenerator;
import com.example.employee_management.DTO.Request.CreateUploadUrlRequest;
import com.example.employee_management.DTO.Response.CreateDownloadUrlResponse;
import com.example.employee_management.DTO.Response.CreateUploadUrlResponse;
import com.example.employee_management.Entity.SubmitAttachment;
import com.example.employee_management.Enum.ErrorCode;
import com.example.employee_management.Exception.AppException;
import com.example.employee_management.Repository.SubmitAttachmentRepository;
import com.example.employee_management.Service.StorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import org.springframework.beans.factory.annotation.Value;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;

import java.time.Duration;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class StorageServiceImpl implements StorageService {
    private final S3Presigner s3Presigner;
    private final SubmitAttachmentRepository submitAttachmentRepository;

    @Value("${aws.s3.bucket-name}")
    private String bucketName;

    private static final long PRESIGNED_EXPIRATION_SECONDS = 900L;

    @Override
    public CreateUploadUrlResponse createUploadUrl(String folderPrefix, CreateUploadUrlRequest request) {
        // 1. Tự sinh UUID ObjectKey: submits/2026/08/{uuid}.ext
        String objectKey = S3KeyGenerator.generateKey(folderPrefix, request.getFileName());

        // 2. Chuẩn bị request PutObject lên S3
        PutObjectRequest objectRequest = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(objectKey)
                .contentType(request.getContentType())
                .build();

        PutObjectPresignRequest presignRequest = PutObjectPresignRequest.builder()
                .signatureDuration(Duration.ofSeconds(PRESIGNED_EXPIRATION_SECONDS))
                .putObjectRequest(objectRequest)
                .build();

        // 3. Lấy Presigned URL từ AWS S3
        String uploadUrl = s3Presigner.presignPutObject(presignRequest).url().toString();

        log.info("Đã tạo Presigned URL cho key: {}", objectKey);

        // 4. Đóng gói trả về Response đầy đủ cho FE
        return CreateUploadUrlResponse.builder()
                .fileName(request.getFileName())
                .objectKey(objectKey)
                .uploadUrl(uploadUrl)
                .expiresIn(PRESIGNED_EXPIRATION_SECONDS)
                .fileSize(request.getFileSize())
                .build();
    }

    @Override
    public CreateDownloadUrlResponse createDownloadUrl(UUID attachmentId) {
        SubmitAttachment attachment = submitAttachmentRepository.findById(attachmentId)
                .orElseThrow(() -> new AppException(ErrorCode.ATTACHMENT_NOT_FOUND));

        GetObjectRequest objectRequest = GetObjectRequest.builder()
                .bucket(bucketName)
                .key(attachment.getFileKey())
                .build();

        GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
                .signatureDuration(Duration.ofSeconds(PRESIGNED_EXPIRATION_SECONDS))
                .getObjectRequest(objectRequest)
                .build();

        String downloadUrl = s3Presigner.presignGetObject(presignRequest).url().toString();

        return CreateDownloadUrlResponse.builder()
                .fileName(attachment.getFileName())
                .objectKey(attachment.getFileKey())
                .downloadUrl(downloadUrl)
                .expiresIn(PRESIGNED_EXPIRATION_SECONDS)
                .build();
    }
}
