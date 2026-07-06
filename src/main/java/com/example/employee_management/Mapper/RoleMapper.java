package com.example.employee_management.Mapper;

import com.example.employee_management.DTO.Request.RoleCreationRequest;
import com.example.employee_management.DTO.Response.RoleResponse;
import com.example.employee_management.Entity.Role;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface RoleMapper {
    Role toEntity(RoleCreationRequest request);

    RoleResponse toRoleResponse(Role role);

    @Mapping(target = "assignedPermissions", ignore = true)
    List<RoleResponse> toRoleResponseList(List<Role> roles);
}
