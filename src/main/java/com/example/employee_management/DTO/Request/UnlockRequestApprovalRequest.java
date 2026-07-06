package com.example.employee_management.DTO.Request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UnlockRequestApprovalRequest {
    @NotNull(message = "Trạng thái phê duyệt không được để trống")
    private Boolean approved;

    private String rejectReason;
}

