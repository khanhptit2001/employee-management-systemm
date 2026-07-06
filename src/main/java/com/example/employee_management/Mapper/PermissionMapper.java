package com.example.employee_management.Mapper;

import com.example.employee_management.DTO.Request.PermissionCreationRequest;
import com.example.employee_management.DTO.Response.PermissionResponse;
import com.example.employee_management.Entity.Permission;
import org.mapstruct.Mapper;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface PermissionMapper {
    Permission toEntity(PermissionCreationRequest request);

    PermissionResponse toPermissionResponse(Permission permission);

    List<PermissionResponse> toPermissionResponseList(List<Permission> permissions);
}

