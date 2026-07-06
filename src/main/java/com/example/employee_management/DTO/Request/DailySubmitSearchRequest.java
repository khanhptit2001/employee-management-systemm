package com.example.employee_management.DTO.Request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DailySubmitSearchRequest {
    @NotNull(message = "Date cannot be null")
    private LocalDate date;
}
