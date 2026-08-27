package com.example.employee_management.DTO.Request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubmitAttachmentRequest {
    @NotBlank(message = "Tên file không được để trống")
    @Size(max = 255, message = "Tên file không được vượt quá 255 ký tự")
    private String fileName;

    @NotBlank(message = "Object key không được để trống")
    @Size(max = 500, message = "Object key không được vượt quá 500 ký tự")
    private String objectKey;

    @NotBlank(message = "Content type không được để trống")
    @Size(max = 100, message = "Content type không được vượt quá 100 ký tự")
    private String contentType;

    @NotNull(message = "Kích thước file không được để trống")
    @Min(value = 1, message = "Kích thước file phải lớn hơn 0")
    private Long fileSize;

    @Size(max = 1000, message = "File URL không được vượt quá 1000 ký tự")
    private String fileUrl;
}
