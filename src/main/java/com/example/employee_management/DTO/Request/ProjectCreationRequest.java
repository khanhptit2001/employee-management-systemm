package com.example.employee_management.DTO.Request;

import com.example.employee_management.Enum.ProjectStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectCreationRequest {
    @NotBlank(message = "Tên project không được để trống")
    @Size(min = 2, max = 200, message = "Tên project phải từ 2 đến 200 ký tự")
    private String projectName;

    private String description;

    private LocalDate startDate;

    private LocalDate endDate;

    private ProjectStatus status;
}

