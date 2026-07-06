package com.example.employee_management.DTO.Request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class TaskUpdateRequest {
    @NotBlank(message = "Tên tác vụ không được để trống")
    @Size(min = 2, max = 100, message = "Tên tác vụ phải từ 2 đến 100 ký tự")
    private String taskName;

    @NotNull(message = "Trạng thái hoạt động không được để trống")
    private Boolean active;
}
