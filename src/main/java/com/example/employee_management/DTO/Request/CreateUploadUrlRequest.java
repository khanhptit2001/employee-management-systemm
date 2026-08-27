package com.example.employee_management.DTO.Request;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateUploadUrlRequest {
    @NotBlank
    @Size(max = 255)
    String fileName;

    @NotBlank
    @Size(max = 100)
    String contentType;

    @NotNull
    @Min(1)
    @Max(10_485_760)
    Long fileSize;
}
