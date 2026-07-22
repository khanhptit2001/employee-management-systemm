package com.example.employee_management.Controller;

import com.example.employee_management.Common.anotation.RateLimit;
import com.example.employee_management.DTO.Request.AuthenticationRequest;
import com.example.employee_management.DTO.Request.RefreshTokenRequest;
import com.example.employee_management.DTO.Request.UserCreationRequest;
import com.example.employee_management.DTO.Response.ApiResponse;
import com.example.employee_management.DTO.Response.RefreshTokenResponse;
import com.example.employee_management.DTO.Response.UserDetailResponse;
import com.example.employee_management.Enum.ErrorCode;
import com.example.employee_management.Exception.AppException;
import com.example.employee_management.Facade.AuthFacadeService;
import com.nimbusds.jose.JOSEException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.text.ParseException;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "auth")
public class AuthController {
    @Autowired
    private AuthFacadeService authFacadeService;

    @Operation(
            summary = "Dang ky tai khoan",
            description = "Dang ky tai khoan moi va tu dong dang nhap"
    )
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<?>> register(@Valid @RequestBody UserCreationRequest request, HttpServletResponse response) {
        return ResponseEntity.ok(ApiResponse.success(200, authFacadeService.register(request, response), "Dang ky thanh cong!"));
    }

    @SecurityRequirement(name = "bearerAuth")
    @PostMapping("/login")
    @RateLimit(limit = 5, period = 60)
    public ResponseEntity<ApiResponse<?>> login(@Valid @RequestBody AuthenticationRequest request, HttpServletResponse response) {
        return ResponseEntity.ok(ApiResponse.success(200, authFacadeService.login(request, response), "Dang nhap thanh cong!"));
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<?>> refreshToken(
            @CookieValue(name = "refreshToken", required = false) String refreshToken,
            HttpServletResponse httpResponse
    ) throws ParseException, JOSEException {
        RefreshTokenResponse response = authFacadeService.refreshToken(refreshToken);
        return ResponseEntity.ok(ApiResponse.success(200, response, "Cap nhat access token thanh cong!"));
    }

    @SecurityRequirement(name = "bearerAuth")
    @PostMapping("/logout")
    public ApiResponse<Void> logout(@CookieValue(name = "refreshToken", required = false) String refreshToken,
                                    HttpServletResponse httpResponse) throws ParseException, JOSEException {
        authFacadeService.logout(refreshToken, httpResponse);
        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Logout thanh cong!")
                .build();
    }

    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/myInfo")
    public ApiResponse<UserDetailResponse> myInfo() throws ParseException, JOSEException {
        return ApiResponse.<UserDetailResponse>builder()
                .code(1000)
                .message("Lay thanh cong thong tin nguoi dung")
                .result(authFacadeService.myInfo())
                .build();
    }
}
