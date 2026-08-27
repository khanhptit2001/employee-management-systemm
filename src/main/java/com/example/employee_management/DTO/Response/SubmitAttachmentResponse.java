package com.example.employee_management.DTO.Response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubmitAttachmentResponse {
    private UUID id;
    private String fileName;
    private String objectKey;
    private String contentType;
    private Long fileSize;
    private String fileUrl;
}
