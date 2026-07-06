package com.example.employee_management.Service.impl;

import com.example.employee_management.DTO.Request.AssignRolesRequest;
import com.example.employee_management.DTO.Request.UserCreationRequest;
import com.example.employee_management.DTO.Request.UserUpdateRequest;
import com.example.employee_management.DTO.Response.UserDetailResponse;
import com.example.employee_management.DTO.Response.UserResponseBase;
import com.example.employee_management.DTO.Response.UserRoleDetailResponse;
import com.example.employee_management.DTO.Response.RoleInfoResponse;
import com.example.employee_management.Entity.Role;
import com.example.employee_management.Entity.User;
import com.example.employee_management.Entity.UserRole;
import com.example.employee_management.Entity.UserRoleId;
import com.example.employee_management.Enum.ErrorCode;
import com.example.employee_management.Exception.AppException;
import com.example.employee_management.Mapper.UserMapper;
import com.example.employee_management.Repository.RoleRepository;
import com.example.employee_management.Repository.UserRepository;
import com.example.employee_management.Repository.UserRoleRepository;
import com.example.employee_management.Service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final UserRoleRepository userRoleRepository;

    //Tao nguoi dung moi
    @Override
    public UserDetailResponse createUser(UserCreationRequest request) {
        //Kiem tra ton tai
        if (userRepository.existsByEmail(request.getEmail())) throw new AppException(ErrorCode.EMAIL_EXIST);
        User user = userMapper.toEntity(request);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        userRepository.save(user);
//       them role
        UserRole userRole = new UserRole();
        userRole.setUserRoleId(new UserRoleId(UUID.fromString(request.getRoleId()), user.getId()));
        userRole.setUser(user);
        userRole.setRole(roleRepository.findById(UUID.fromString(request.getRoleId())).orElseThrow(() -> new AppException(ErrorCode.ROLE_NOT_FOUND)));
        userRoleRepository.save(userRole);

        UserDetailResponse userDetailResponse = userMapper.toUserDetailResponse(userRepository.save(user));
        userDetailResponse.setRole(roleRepository.findById(UUID.fromString(request.getRoleId())).orElseThrow(() -> new AppException(ErrorCode.ROLE_NOT_FOUND)).getName());
        return userDetailResponse;
    }

    //Cap nhat thong tin nguoi dung
    @Override
    public UserDetailResponse updateUser(UserUpdateRequest request, UUID userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
//        if (!user.getUsername().equals(request.getUsername())) {
//            if (userRepository.existsByUsername(request.getUsername())) throw new AppException(ErrorCode.USERNAME_EXIST);
//        }
        userMapper.update(user, request);
        // Xử lý riêng phần password vì cần encode
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            if (passwordEncoder.matches(request.getPassword(), user.getPassword())) {
                throw new AppException(ErrorCode.PASSWORD_DUPLICATED);
            }
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        return userMapper.toUserDetailResponse(userRepository.save(user));
    }

    @Override
    public User findUser(UUID Id) {
        return userRepository.findById(Id).orElseThrow(()-> new AppException(ErrorCode.USER_NOT_FOUND));
    }

    //Lay all user
    @Override
    public List<UserDetailResponse> getAllUser() {
        List<User> userList = userRepository.findAll();
        List<UserDetailResponse> userResponsesList = userMapper.toUserDetailResponseList(userList);
        return userResponsesList;
    }

    @Override
    public List<User> findUsersByIds(Set<UUID> memberIds) {
        List<User> users = userRepository.findAllById(memberIds);
        return users;
    }

    @Override
    public UserResponseBase searchUser(String email) {
        User user = userRepository.findByEmail(email).orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        return userMapper.toUserBaseResponse(user);
    }

    @Override
    public Optional<User> findById(UUID userId) {

        return userRepository.findById(userId);
    }

    @Override
    @Transactional
    public UserRoleDetailResponse assignRolesToUser(AssignRolesRequest request) {
        // validate
        User user = userRepository.findById(request.getUserId()).orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        Set<UUID> roleIds = request.getRoleIds();
        List<Role> roles = roleRepository.findAllById(roleIds);
        if(roles.size() != roleIds.size()) {
            throw new AppException(ErrorCode.USER_INVALID);
        }
        // delete to avoid repeat
        List<UserRole> userRoleExits = userRoleRepository.findAllByUserId(request.getUserId());
        if(!userRoleExits.isEmpty()) {
            userRoleRepository.deleteAll(userRoleExits);
        }

        // create new user-role mappings
        List<UserRole> userRoles = roles.stream().map(role -> {
            UserRole userRole = new UserRole();
            userRole.setUserRoleId(new UserRoleId(role.getId(), user.getId()));
            userRole.setUser(user);
            userRole.setRole(role);
            return userRole;
        }).toList();
        userRoleRepository.saveAll(userRoles);

        Set<RoleInfoResponse> assignedRoles = roles.stream()
                .map(role -> RoleInfoResponse.builder()
                        .id(role.getId())
                        .name(role.getName())
                        .build())
                .collect(Collectors.toSet());

        return UserRoleDetailResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .username(user.getUsername())
                .fullName(user.getFullName())
                .phone(user.getPhone())
                .status(user.getStatus())
                .roles(assignedRoles)
                .build();
    }
}
