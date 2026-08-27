package com.example.employee_management.DTO.Response;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateUploadUrlResponse {
    private String fileName;
    private String objectKey;
    private String uploadUrl;
    private long expiresIn;
    private Long fileSize;
}
