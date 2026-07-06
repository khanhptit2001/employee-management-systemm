package com.example.employee_management.Mapper;

import com.example.employee_management.DTO.Request.UnlockRequestCreationRequest;
import com.example.employee_management.DTO.Response.UnlockRequestResponse;
import com.example.employee_management.Entity.UnlockRequest;
import org.mapstruct.Mapper;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface UnlockRequestMapper {
    UnlockRequest toEntity(UnlockRequestCreationRequest request);

    UnlockRequestResponse toResponse(UnlockRequest entity);

    List<UnlockRequestResponse> toResponseList(List<UnlockRequest> entities);
}

