package com.example.employee_management.Service;

import com.example.employee_management.DTO.Request.AssignRolesRequest;
import com.example.employee_management.DTO.Request.UserCreationRequest;
import com.example.employee_management.DTO.Request.UserUpdateRequest;
import com.example.employee_management.DTO.Response.*;
import com.example.employee_management.Entity.User;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface UserService {
    UserDetailResponse createUser(UserCreationRequest request);

    UserDetailResponse updateUser(UserUpdateRequest request, UUID userId);

    UserDetailResponse findUserBaseInfor(UUID Id);

    PagedResponse<UserDetailResponse> getAllUser(int page, int size, String sortBy, String sortDir, String search);

    UserResponseBase searchUser(String email);

    Optional<User> findById(UUID userId);

    UserResponseFullInfor getUserFullInfor(UUID userId);

    UserRoleDetailResponse assignRolesToUser(AssignRolesRequest request);

    void deleteUser(UUID userId);
}
