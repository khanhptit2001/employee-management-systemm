package com.example.employee_management.security;

import com.example.employee_management.DTO.Response.ApiResponse;
import com.example.employee_management.Enum.ErrorCode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;

import java.io.IOException;

public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {
    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authenticationException)
            throws IOException, ServletException {
        ErrorCode errorCode = resolveErrorCode(authenticationException);
        response.setStatus(errorCode.getStatusCode().value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        ApiResponse<?> apiResponse = ApiResponse.builder()
                .code(errorCode.getCode())
                .message(errorCode.getMessage())
                .build();

        ObjectMapper objectMapper = new ObjectMapper();
        response.getWriter().write(objectMapper.writeValueAsString(apiResponse));
        response.flushBuffer();
    }

    private ErrorCode resolveErrorCode(AuthenticationException authenticationException) {
        Throwable cause = authenticationException;
        while (cause != null) {
            String message = cause.getMessage();
            System.out.println("=== EXCEPTION LAYER CLASS: " + cause.getClass().getName() + " | MESSAGE: " + message);
            if (message.contains("TOKEN_EXPIRED")) {
                return ErrorCode.TOKEN_EXPIRED;
            }
            if (message.contains("TOKEN_INVALID")) {
                return ErrorCode.TOKEN_INVALID;
            }
            if (cause instanceof org.springframework.security.authentication.InsufficientAuthenticationException) {
                // Bạn có thể trả về TOKEN_INVALID để báo cho client biết token họ gửi lên bị lỗi/sai cấu trúc
                return ErrorCode.TOKEN_INVALID;
            }
            cause = cause.getCause();
        }
        return ErrorCode.UNAUTHENTICATED;
    }
}
