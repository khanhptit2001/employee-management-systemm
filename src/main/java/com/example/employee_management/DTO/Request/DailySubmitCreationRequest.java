package com.example.employee_management.DTO.Request;

import com.example.employee_management.Enum.WorkType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DailySubmitCreationRequest {
    @NotNull(message = "Employee ID không được để trống")
    private UUID employeeId;

    @NotNull(message = "Project ID không được để trống")
    private UUID projectId;

    @NotNull(message = "Task ID không được để trống")
    private UUID taskId;

    @NotNull(message = "Ngày submit không được để trống")
    private LocalDate date;

    @NotNull(message = "Số giờ làm việc không được để trống")
    @DecimalMin(value = "0.1", message = "Số giờ làm việc phải lớn hơn 0")
    @DecimalMax(value = "24.0", message = "Số giờ làm việc không thể vượt quá 24 giờ")
    private BigDecimal hoursWorked;

    @NotBlank(message = "Mô tả công việc không được để trống")
    @Size(max = 1000, message = "Mô tả không được vượt quá 1000 ký tự")
    private String workDescription;

    private WorkType workType = WorkType.NORMAL;

    @Valid
    private List<SubmitAttachmentRequest> attachments;
}
