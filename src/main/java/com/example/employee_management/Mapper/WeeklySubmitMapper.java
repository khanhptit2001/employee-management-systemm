package com.example.employee_management.Mapper;

import com.example.employee_management.DTO.Response.WeeklySubmitResponse;
import com.example.employee_management.Entity.WeeklySubmit;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface WeeklySubmitMapper {
	@Mapping(source = "employee.id", target = "employeeId")
	@Mapping(source = "employee.fullName", target = "employeeName")
	@Mapping(source = "employee.email", target = "employeeEmail")
	@Mapping(source = "approvedBy.id", target = "approvedById")
	@Mapping(source = "approvedBy.fullName", target = "approvedByName")
	WeeklySubmitResponse toWeeklySubmitResponse(WeeklySubmit weeklySubmit);

	List<WeeklySubmitResponse> toWeeklySubmitResponseList(List<WeeklySubmit> weeklySubmits);
}
