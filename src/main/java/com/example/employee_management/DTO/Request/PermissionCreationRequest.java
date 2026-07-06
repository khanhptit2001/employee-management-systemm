package com.example.employee_management.DTO.Request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PermissionCreationRequest {
    @NotBlank(message = "Tên permission không được để trống")
    @Size(min = 2, max = 50, message = "Tên permission phải từ 2 đến 50 ký tự")
    private String name;

    private String description;
}

