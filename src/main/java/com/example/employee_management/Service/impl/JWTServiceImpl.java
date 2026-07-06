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
    @Value("${jwt.signer_key}")
    private String SIGNER_KEY;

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
    public  String generateToken(User user) {
        JWSHeader jwsHeader = new JWSHeader(JWSAlgorithm.HS512);
        JWTClaimsSet jwtClaimsSet = new JWTClaimsSet.Builder()
                .subject(String.valueOf(user.getId()))
                .issuer("WinDra")
                .issueTime(new Date())
                .expirationTime(new Date(
                        Instant.now().plus(1000, ChronoUnit.HOURS).toEpochMilli()
                ))
                .jwtID(UUID.randomUUID().toString())
                .claim("scope", buildScope(user))
                .build();
        Payload payload = new Payload(jwtClaimsSet.toJSONObject());
        JWSObject jwsObject = new JWSObject(jwsHeader, payload);
        try{
            jwsObject.sign(new MACSigner(SIGNER_KEY.getBytes()));
            return jwsObject.serialize();
        } catch (JOSEException e) {
            log.error("Khong the tao token", e);
            throw  new RuntimeException(e);
        }
    }
    @Override
    public  SignedJWT verifyToken(String token) throws ParseException, JOSEException {
        JWSVerifier jwsVerifier = new MACVerifier(SIGNER_KEY);
        SignedJWT signedJWT = SignedJWT.parse(token);

        Date expiration = signedJWT.getJWTClaimsSet().getExpirationTime();
        boolean verifired = signedJWT.verify(jwsVerifier);

        if (!(verifired && expiration.after(new Date()))
                || (invalidatedTokenRepository.existsById(signedJWT.getJWTClaimsSet().getJWTID()))) {
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }
        return signedJWT;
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
