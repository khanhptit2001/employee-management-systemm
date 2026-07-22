package com.example.employee_management.Facade;

import com.example.employee_management.DTO.Request.AuthenticationRequest;
import com.example.employee_management.DTO.Request.RefreshTokenRequest;
import com.example.employee_management.DTO.Request.UserCreationRequest;
import com.example.employee_management.DTO.Response.AuthenticationResponse;
import com.example.employee_management.DTO.Response.RefreshTokenResponse;
import com.example.employee_management.DTO.Response.UserDetailResponse;
import com.example.employee_management.Entity.User;
import com.example.employee_management.Entity.UserRole;
import com.example.employee_management.Enum.ErrorCode;
import com.example.employee_management.Exception.AppException;
import com.example.employee_management.Mapper.UserMapper;
import com.example.employee_management.Repository.UserRoleRepository;
import com.example.employee_management.Service.AuthService;
import com.example.employee_management.Service.JWTService;
import com.example.employee_management.Service.UserService;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jwt.SignedJWT;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

import java.text.ParseException;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@Slf4j
@RequiredArgsConstructor
public class AuthFacadeService {
    private final AuthService authService;
    private final JWTService jwtService;
    private final UserService userService;
    private final UserMapper userMapper;
    private final UserRoleRepository userRoleRepository;

    public UserDetailResponse myInfo() throws ParseException, JOSEException {
        SignedJWT signedJWT = jwtService.verifyAccessToken(jwtService.takeToken());
        return authService.myInfo(signedJWT.getJWTClaimsSet().getSubject());
    }

    public AuthenticationResponse login(AuthenticationRequest request, HttpServletResponse response) {
        User user = authService.login(request.getEmail(), request.getPassword());
        UserDetailResponse userDetailResponse = userMapper.toUserDetailResponse(user);
        List<UserRole> userRoles = userRoleRepository.findAllByUserId(user.getId());
        Set<String> roleName = userRoles.stream()
                .map(ur -> ur.getRole().getName())
                .collect(Collectors.toSet());
        userDetailResponse.setRoleName(roleName);
        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);
        ResponseCookie springCookie = ResponseCookie.from("refreshToken", refreshToken)
                .httpOnly(true)    // Chống XSS (FE không thể đọc bằng JS)
                .secure(true)
                .path("/api/v1/auth/refresh") //Chỉ endpoint này mới được trình duyệt gửi cookie lên
                .maxAge(30 * 24 * 60 * 60)   // Thời gian sống của cookie (30 ngày, tính bằng giây)
                .sameSite("Lax")   // 🛡Chống tấn công CSRF
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, springCookie.toString());
        return AuthenticationResponse.builder()
                .accessToken(accessToken)
                .authenticated(true)
                .user(userDetailResponse)
                .build();
    }

    public RefreshTokenResponse refreshToken(String refreshToken) throws ParseException, JOSEException {
        if (refreshToken == null || refreshToken.isEmpty()) {
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }
        SignedJWT signedJWT = jwtService.verifyRefreshToken(refreshToken);
        User user = userService.findById(UUID.fromString(signedJWT.getJWTClaimsSet().getSubject()))
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        return RefreshTokenResponse.builder()
                .accessToken(jwtService.generateAccessToken(user))
                .build();
    }

    public void logout(String refreshToken, HttpServletResponse httpResponse) throws ParseException, JOSEException {
        SignedJWT signedJWT = jwtService.verifyAccessToken(jwtService.takeToken());
        String id = signedJWT.getJWTClaimsSet().getJWTID();
        Date expiryTime = signedJWT.getJWTClaimsSet().getExpirationTime();
        ResponseCookie deleteCookie = ResponseCookie.from("refreshToken", "")
                .httpOnly(true)
                .secure(true)
                .path("/api/v1/auth/refresh") // Phải trùng khít với path lúc tạo cookie khi Login
                .maxAge(0)                    // Đặt bằng 0 để xóa ngay lập tức
                .sameSite("Lax")
                .build();

        // Đính cookie xóa vào response header
        httpResponse.addHeader(HttpHeaders.SET_COOKIE, deleteCookie.toString());
        authService.logout(id, expiryTime);
        log.warn("Logout thanh cong!");
    }

    public AuthenticationResponse register(UserCreationRequest request, HttpServletResponse response) {
        UserDetailResponse userDetailResponse = userService.createUser(request);
        String accessToken = jwtService.generateAccessToken(authService.login(request.getEmail(), request.getPassword()));
        String refreshToken = jwtService.generateRefreshToken(authService.login(request.getEmail(), request.getPassword()));
        log.info("Dang ky user thanh cong");
        ResponseCookie cookie = ResponseCookie.from("refreshToken", refreshToken)
                .httpOnly(true)
                .secure(true)
                .path("/api/v1/auth/refresh")
                .maxAge(30 * 24 * 60 * 60)
                .sameSite("Lax")
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
        return AuthenticationResponse.builder()
                .accessToken(accessToken)
                .authenticated(true)
                .refreshToken(refreshToken)
                .user(userDetailResponse)
                .build();
    }
}
