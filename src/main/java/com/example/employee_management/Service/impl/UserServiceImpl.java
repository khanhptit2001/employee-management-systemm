package com.example.employee_management.Service.impl;

import com.example.employee_management.DTO.Request.AssignRolesRequest;
import com.example.employee_management.DTO.Request.UserCreationRequest;
import com.example.employee_management.DTO.Request.UserUpdateRequest;
import com.example.employee_management.DTO.Response.PagedResponse;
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
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import jakarta.transaction.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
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
        String roleName = roleRepository.findById(UUID.fromString(request.getRoleId()))
                .orElseThrow(() -> new AppException(ErrorCode.ROLE_NOT_FOUND))
                .getName();
        userDetailResponse.setRoleName(Set.of(roleName));
        return userDetailResponse;
    }

    //Cap nhat thong tin nguoi dung
    @Override
    @CacheEvict(value = "user:detail", key = "#userId")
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
    @Cacheable(value = "user:detail", key = "#id")
    public UserDetailResponse findUser(UUID id) {
        log.info("chay vao day");
        User user = userRepository.findById(id).orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        List<UserRole> userRole = userRoleRepository.findAllByUserId(id);
        Set<String> roleName = userRole.stream()
                .map(ur -> ur.getRole().getName())
                .collect(Collectors.toSet());

        UserDetailResponse  userDetailResponse = userMapper.toUserDetailResponse(user);
        userDetailResponse.setRoleName(roleName);
        return userDetailResponse;
    }

    //Lay all user
    @Override
    public PagedResponse<UserDetailResponse> getAllUser(int page, int size, String sortBy, String sortDir, String search) {
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<User> userPage;
        if (search != null && !search.trim().isEmpty()) {
            userPage = userRepository.findByEmailContainingIgnoreCaseOrFullNameContainingIgnoreCaseAndIsDeletedFalse(search.trim(), search.trim(), pageable);
        } else {
            userPage = userRepository.findByIsDeletedFalse(pageable);
        }

        List<UserDetailResponse> content = userPage.getContent().stream().map(user -> {
            List<UserRole> userRoles = userRoleRepository.findAllByUserId(user.getId());
            Set<String> roleNames = userRoles.stream()
                    .map(userRole -> userRole.getRole().getName())
                    .collect(Collectors.toSet());
            UserDetailResponse userDetailResponse = userMapper.toUserDetailResponse(user);
            userDetailResponse.setRoleName(roleNames);
            return userDetailResponse;
        }).toList();

        return PagedResponse.<UserDetailResponse>builder()
                .content(content)
                .page(userPage.getNumber())
                .size(userPage.getSize())
                .totalElements(userPage.getTotalElements())
                .totalPages(userPage.getTotalPages())
                .last(userPage.isLast())
                .build();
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
    @CacheEvict(value = "user:detail", key = "#request.userId")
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

    @Override
    @CacheEvict(value = "user:detail", key = "#userId")
    public void deleteUser(UUID userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        user.setDeleted(true);
        userRepository.save(user);
    }
}
