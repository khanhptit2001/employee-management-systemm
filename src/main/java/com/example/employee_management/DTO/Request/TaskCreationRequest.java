package com.example.employee_management.DTO.Request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TaskCreationRequest {
    @NotBlank(message = "Tên tác vụ không được để trống")
    @Size(min = 2, message = "Tên tác vụ phải có ít nhất 2 ký tự")
    private String taskName;

    private Boolean active;
}
