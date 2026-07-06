package com.example.employee_management.Service.impl;

import com.example.employee_management.DTO.Request.PermissionCreationRequest;
import com.example.employee_management.DTO.Response.PagedResponse;
import com.example.employee_management.DTO.Response.PermissionResponse;
import com.example.employee_management.Entity.Permission;
import com.example.employee_management.Enum.ErrorCode;
import com.example.employee_management.Exception.AppException;
import com.example.employee_management.Mapper.PermissionMapper;
import com.example.employee_management.Repository.PermissionRepository;
import com.example.employee_management.Service.PermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PermissionServiceImpl implements PermissionService {
    private final PermissionRepository permissionRepository;
    private final PermissionMapper permissionMapper;

    @Override
    public PagedResponse<PermissionResponse> getAllPermissions(int page, int size, String sortBy, String sortDir, String search) {
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Permission> permissionPage;
        if (search != null && !search.trim().isEmpty()) {
            permissionPage = permissionRepository.findByNameContainingIgnoreCase(search.trim(), pageable);
        } else {
            permissionPage = permissionRepository.findAll(pageable);
        }

        PagedResponse<PermissionResponse> pagedResponse = PagedResponse.<PermissionResponse>builder()
                .content(permissionMapper.toPermissionResponseList(permissionPage.getContent()))
                .page(permissionPage.getNumber())
                .size(permissionPage.getSize())
                .totalElements(permissionPage.getTotalElements())
                .totalPages(permissionPage.getTotalPages())
                .last(permissionPage.isLast())
                .build();
        return pagedResponse;
    }

    @Override
    public PermissionResponse createPermission(PermissionCreationRequest request) {
        if (permissionRepository.existsByName(request.getName())) {
            throw new AppException(ErrorCode.PERMISSION_EXIST);
        }
        Permission newPermission = permissionMapper.toEntity(request);
        return permissionMapper.toPermissionResponse(permissionRepository.save(newPermission));
    }

    @Override
    public PermissionResponse updatePermission(UUID id, PermissionCreationRequest request) {
        Permission permission = permissionRepository.findById(id).orElseThrow(() -> new AppException(ErrorCode.PERMISSION_NOT_FOUND));
        if (permissionRepository.existsByName(request.getName())) {
            throw new AppException(ErrorCode.PERMISSION_EXIST);
        }
        permission.setName(request.getName());
        permission.setDescription(request.getDescription());
        return permissionMapper.toPermissionResponse(permissionRepository.save(permission));
    }

    @Override
    public PermissionResponse deletePermission(UUID id) {
        Permission permission = permissionRepository.findById(id).orElseThrow(() -> new AppException(ErrorCode.PERMISSION_NOT_FOUND));
        permissionRepository.delete(permission);
        return permissionMapper.toPermissionResponse(permission);
    }
}

