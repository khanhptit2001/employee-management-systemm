package com.example.employee_management.DTO.Response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)

public class ApiResponse<T> {
    private int code;
    private String message;
    private T result;

    public static ApiResponse<?> success(int code, Object response, String message) {
        return ApiResponse.builder()
                .code(code)
                .message(message)
                .result(response)
                .build();
    }

    public static <T> ApiResponse<T> error(int code, String message) {
        return ApiResponse.<T>builder()
                .code(code)
                .message(message)
                .build();
    }
}
