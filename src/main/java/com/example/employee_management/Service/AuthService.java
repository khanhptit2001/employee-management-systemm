package com.example.employee_management.Service;

import com.example.employee_management.DTO.Response.UserDetailResponse;
import com.example.employee_management.Entity.User;

import java.util.Date;

public interface AuthService {
    UserDetailResponse myInfo(String id);
    User login(String userName, String password);
    void logout(String id, Date expiryTime);
    User getCurrentUser();
    String getCurrentUserId();
    String getCurrentUserDisplayName();
    String getCurrentUserRole();
}
