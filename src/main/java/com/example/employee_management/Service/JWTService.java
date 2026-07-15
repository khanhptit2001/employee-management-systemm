package com.example.employee_management.Service;

import com.example.employee_management.Entity.User;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jwt.SignedJWT;

import java.text.ParseException;

public interface JWTService {
    String takeToken();
    String generateAccessToken(User user);
    String generateRefreshToken(User user);
    SignedJWT verifyAccessToken(String token) throws ParseException, JOSEException;
    SignedJWT verifyRefreshToken(String token) throws ParseException, JOSEException;
}
