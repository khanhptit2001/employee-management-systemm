package com.example.employee_management.DTO.Request;

import com.example.employee_management.Enum.FineStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FineCreationRequest {
    @NotNull(message = "EmployeeId khong duoc de trong")
    private UUID employeeId;

    @NotNull(message = "UnlockRequestId khong duoc de trong")
    private UUID unlockRequestId;

    @NotNull(message = "So tien phat khong duoc de trong")
    @DecimalMin(value = "0.01", message = "So tien phat phai lon hon 0")
    private BigDecimal amount;

    @NotBlank(message = "Ly do phat khong duoc de trong")
    @Size(min = 5, max = 500, message = "Ly do phat phai tu 5 den 500 ky tu")
    private String reason;

    private FineStatus status;
}
