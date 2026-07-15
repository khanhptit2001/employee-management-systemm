package com.example.employee_management.Mapper;

import com.example.employee_management.DTO.Response.FineResponse;
import com.example.employee_management.Entity.Fine;
import org.mapstruct.Mapper;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface FineMapper {
    FineResponse toResponse(Fine entity);

    List<FineResponse> toResponseList(List<Fine> entities);
}
