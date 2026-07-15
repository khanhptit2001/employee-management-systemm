package com.example.employee_management.Service.impl;

import com.example.employee_management.Entity.RolePermission;
import com.example.employee_management.Entity.User;
import com.example.employee_management.Entity.UserRole;
import com.example.employee_management.Enum.ErrorCode;
import com.example.employee_management.Exception.AppException;
import com.example.employee_management.Repository.InvalidatedTokenRepository;
import com.example.employee_management.Repository.RolePermissionRepository;
import com.example.employee_management.Repository.UserRoleRepository;
import com.example.employee_management.Service.JWTService;
import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.text.ParseException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class JWTServiceImpl implements JWTService {
    @Value("${jwt.access_signer_key}")
    private String ACCESS_SIGNER_KEY;

    @Value("${jwt.refresh_signer_key}")
    private String REFRESH_SIGNER_KEY;

    private final InvalidatedTokenRepository invalidatedTokenRepository;
    private final UserRoleRepository  userRoleRepository;
    private final RolePermissionRepository rolePermissionRepository;

    @Override
    public String  takeToken() {
        // Lay token dang nhap hien tai
        JwtAuthenticationToken jwtAuthenticationToken = (JwtAuthenticationToken) SecurityContextHolder
                .getContext().getAuthentication();
        //Lay chuoi token
        String jwtToken = jwtAuthenticationToken.getToken().getTokenValue();

        return jwtToken;
    }
    @Override
    public  String generateAccessToken(User user) {
        JWSHeader jwsHeader = new JWSHeader(JWSAlgorithm.HS512);
        JWTClaimsSet jwtClaimsSet = new JWTClaimsSet.Builder()
                .subject(String.valueOf(user.getId()))
                .issuer("WinDra")
                .claim("tokenType", "ACCESS")
                .issueTime(new Date())
                .expirationTime(new Date(
                        Instant.now().plus(1, ChronoUnit.DAYS).toEpochMilli()
                ))
                .jwtID(UUID.randomUUID().toString())
                .claim("scope", buildScope(user))
                .build();
        Payload payload = new Payload(jwtClaimsSet.toJSONObject());
        JWSObject jwsObject = new JWSObject(jwsHeader, payload);
        try{
            jwsObject.sign(new MACSigner(ACCESS_SIGNER_KEY.getBytes()));
            return jwsObject.serialize();
        } catch (JOSEException e) {
            log.error("Khong the tao token", e);
            throw  new RuntimeException(e);
        }
    }

    @Override
    public  String generateRefreshToken(User user) {
        JWSHeader jwsHeader = new JWSHeader(JWSAlgorithm.HS512);
        JWTClaimsSet jwtClaimsSet = new JWTClaimsSet.Builder()
                .subject(String.valueOf(user.getId()))
                .issuer("WinDra")
                .claim("tokenType", "REFRESH")
                .issueTime(new Date())
                .expirationTime(new Date(
                        Instant.now().plus(30, ChronoUnit.DAYS).toEpochMilli()
                ))
                .jwtID(UUID.randomUUID().toString())
                .build();
        Payload payload = new Payload(jwtClaimsSet.toJSONObject());
        JWSObject jwsObject = new JWSObject(jwsHeader, payload);
        try{
            jwsObject.sign(new MACSigner(REFRESH_SIGNER_KEY.getBytes()));
            return jwsObject.serialize();
        } catch (JOSEException e) {
            log.error("Khong the tao token", e);
            throw  new RuntimeException(e);
        }
    }
    @Override
    public  SignedJWT verifyAccessToken(String token) throws ParseException, JOSEException {
        return verifyToken(token, ACCESS_SIGNER_KEY);
    }

    @Override
    public SignedJWT verifyRefreshToken(String token) throws ParseException, JOSEException {
        try {
            return verifyToken(token, REFRESH_SIGNER_KEY);
        } catch (AppException ex) {
            if (ex.getErrorCode() == ErrorCode.TOKEN_EXPIRED) {
                throw ex;
            }
            SignedJWT signedJWT = verifyToken(token, ACCESS_SIGNER_KEY);
            String tokenType = signedJWT.getJWTClaimsSet().getStringClaim("tokenType");
            if (!"REFRESH".equals(tokenType)) {
                throw ex;
            }
            return signedJWT;
        }
    }

    private SignedJWT verifyToken(String token, String signerKey) throws ParseException, JOSEException {
        try {
            JWSVerifier jwsVerifier = new MACVerifier(signerKey);
            SignedJWT signedJWT = SignedJWT.parse(token);

            Date expiration = signedJWT.getJWTClaimsSet().getExpirationTime();
            if (expiration != null && !expiration.after(new Date())) {
                throw new AppException(ErrorCode.TOKEN_EXPIRED);
            }

            boolean verifired = signedJWT.verify(jwsVerifier);
            if (!verifired || invalidatedTokenRepository.existsById(signedJWT.getJWTClaimsSet().getJWTID())) {
                throw new AppException(ErrorCode.TOKEN_INVALID);
            }
            return signedJWT;
        } catch (ParseException | JOSEException e) {
            throw new AppException(ErrorCode.TOKEN_INVALID);
        }
    }

    private List<String> buildScope(User user) {
        List<String> scope = new ArrayList<>();
        List<UserRole>  userRoles =userRoleRepository.findAllByUserId(user.getId());
        if(!CollectionUtils.isEmpty(userRoles)) {
            userRoles.forEach(userRole -> {
                scope.add("ROLE_" + userRole.getRole().getName());
                List<RolePermission> rolePermissionList = rolePermissionRepository.findAllByRoleId(userRole.getRole().getId());
                if(!CollectionUtils.isEmpty(rolePermissionList)) {
                    rolePermissionList.forEach(rolePermission -> {
                       scope.add(rolePermission.getPermission().getName());
                    });
                }
            });
        }
        return scope;
    }
}
