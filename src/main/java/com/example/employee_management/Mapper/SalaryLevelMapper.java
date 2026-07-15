package com.example.employee_management.Mapper;

import com.example.employee_management.DTO.Request.SalaryLevelRequest;
import com.example.employee_management.DTO.Response.SalaryLevelResponse;
import com.example.employee_management.Entity.SalaryLevel;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface SalaryLevelMapper {
    SalaryLevel toEntity(SalaryLevelRequest request);

    SalaryLevelResponse toResponse(SalaryLevel salaryLevel);

    List<SalaryLevelResponse> toResponseList(List<SalaryLevel> salaryLevels);

    void update(@MappingTarget SalaryLevel salaryLevel, SalaryLevelRequest request);
}
