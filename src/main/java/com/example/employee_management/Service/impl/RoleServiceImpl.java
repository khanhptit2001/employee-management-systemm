package com.example.employee_management.Service.impl;

import com.example.employee_management.DTO.Request.AssignPermissionsRequest;
import com.example.employee_management.DTO.Request.RoleCreationRequest;
import com.example.employee_management.DTO.Response.PagedResponse;
import com.example.employee_management.DTO.Response.RolePermissionAssignmentResponse;
import com.example.employee_management.DTO.Response.RoleResponse;
import com.example.employee_management.Entity.Permission;
import com.example.employee_management.Entity.RolePermission;
import com.example.employee_management.Entity.RolePermissionId;
import com.example.employee_management.Enum.ErrorCode;
import com.example.employee_management.Entity.Role;
import com.example.employee_management.Exception.AppException;
import com.example.employee_management.Mapper.RoleMapper;
import com.example.employee_management.Repository.PermissionRepository;
import com.example.employee_management.Repository.RolePermissionRepository;
import com.example.employee_management.Repository.RoleRepository;
import com.example.employee_management.Service.RoleService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {
    private final RoleRepository roleRepository;
    private final RoleMapper roleMapper;
    private final PermissionRepository permissionRepository;
    private final RolePermissionRepository rolePermissionRepository;
    @Override
    public PagedResponse<RoleResponse> getAllRoles(int page, int size, String sortBy, String sortDir, String search) {
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Role> rolePage;
        if (search != null && !search.trim().isEmpty()) {
            rolePage = roleRepository.findByNameContainingIgnoreCase(search.trim(), pageable);
        } else {
            rolePage = roleRepository.findAll(pageable);
        }
        List<RoleResponse> roleResponses = rolePage.getContent().stream().map(roleMapper::toRoleResponse).collect(Collectors.toList());
        roleResponses.stream().forEach(roleResponse -> {;
            List<RolePermission> rolePermission = rolePermissionRepository.findAllByRoleId(roleResponse.getId());
            if(rolePermission != null) {
                roleResponse.setAssignedPermissions(rolePermission.stream().map(rp -> rp.getPermission().getName()).collect(Collectors.toSet()));
            } else {
                roleResponse.setAssignedPermissions(Set.of());
            }
        });
        PagedResponse<RoleResponse> pagedResponse = PagedResponse.<RoleResponse>builder()
                .content(roleResponses)
                .page(rolePage.getNumber())
                .size(rolePage.getSize())
                .totalElements(rolePage.getTotalElements())
                .totalPages(rolePage.getTotalPages())
                .last(rolePage.isLast())
                .build();
        return pagedResponse;
    }

    @Override
    public RoleResponse createRole(RoleCreationRequest request) {
        if(roleRepository.existsByName(request.getName())) {
            throw new AppException(ErrorCode.ROLE_EXIST);
        }
        Role newRole = roleMapper.toEntity(request);
        return roleMapper.toRoleResponse(roleRepository.save(newRole));
    }

    @Override
    public RoleResponse updateRole(UUID id,  RoleCreationRequest request) {
        Role role = roleRepository.findById(id).orElseThrow(() -> new AppException(ErrorCode.ROLE_NOT_FOUND));
        if(roleRepository.existsByName(request.getName())) {
            throw new AppException(ErrorCode.ROLE_EXIST);
        }
        role.setName(request.getName());
        return roleMapper.toRoleResponse(roleRepository.save(role));
    }

    @Override
    public RoleResponse deleteRole(UUID id) {
        Role role = roleRepository.findById(id).orElseThrow(() -> new AppException(ErrorCode.ROLE_NOT_FOUND));
        roleRepository.delete(role);
        return roleMapper.toRoleResponse(role);
    }

    @Override
    @Transactional
    public RolePermissionAssignmentResponse assignPermissionsToRole(AssignPermissionsRequest request) {
        // validate
        Role role  = roleRepository.findById(request.getRoleId()).orElseThrow(() -> new AppException(ErrorCode.ROLE_NOT_FOUND));
        Set<UUID> permissionIds = request.getPermissionIds();
        List<Permission> permissions = permissionRepository.findAllById(permissionIds);
        if(permissions.size() != permissionIds.size()) {
            throw new AppException(ErrorCode.PERMISSION_INVALID);
        }
        // delete rolePermission exits to avoid repeat
        RolePermission rolePermission = rolePermissionRepository.findByRoleId(role.getId());
        if(rolePermission != null) {
            rolePermissionRepository.delete(rolePermission);
        }
        // create new rolePermission
        List<RolePermission> rolePermissionList = permissions.stream().map(permission -> {
            RolePermissionId rpId = new RolePermissionId(role.getId(), permission.getId());
            RolePermission rp = new RolePermission();
            rp.setId(rpId);
            rp.setRole(role);
            rp.setPermission(permission);
            return rp;
        }).toList();
        rolePermissionRepository.saveAll(rolePermissionList);
        // return response
        Set<String> permissionNames = permissions.stream().map(permission -> permission.getName())
                .collect(Collectors.toSet());
        return RolePermissionAssignmentResponse.builder()
                .roleId(request.getRoleId())
                .roleName(role.getName())
                .assignedPermissions(permissionNames)
                .build();
    }
}
