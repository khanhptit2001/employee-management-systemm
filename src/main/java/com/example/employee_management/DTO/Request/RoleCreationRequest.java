package com.example.employee_management.DTO.Request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class RoleCreationRequest {
    @NotBlank(message = "Tên quyền không được để trống")
    @Size(min = 2, max = 50, message = "Tên quyền phải từ 2 đến 50 ký tự")
    private String name;
}
