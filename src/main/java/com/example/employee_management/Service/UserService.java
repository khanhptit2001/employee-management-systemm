package com.example.employee_management.Service;

import com.example.employee_management.DTO.Request.AssignRolesRequest;
import com.example.employee_management.DTO.Request.UserCreationRequest;
import com.example.employee_management.DTO.Request.UserUpdateRequest;
import com.example.employee_management.DTO.Response.UserDetailResponse;
import com.example.employee_management.DTO.Response.UserResponseBase;
import com.example.employee_management.DTO.Response.UserRoleDetailResponse;
import com.example.employee_management.Entity.User;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface UserService {
    UserDetailResponse createUser(UserCreationRequest request);

    UserDetailResponse updateUser(UserUpdateRequest request, UUID userId);

    User findUser(UUID Id);

    List<UserDetailResponse> getAllUser();

    List<User> findUsersByIds(Set<UUID> memberIds);

    UserResponseBase searchUser(String email);

    Optional<User> findById(UUID userId);

    UserRoleDetailResponse assignRolesToUser(AssignRolesRequest request);
}
