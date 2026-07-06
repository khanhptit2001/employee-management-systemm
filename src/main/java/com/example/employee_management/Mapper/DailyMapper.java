package com.example.employee_management.Mapper;

import com.example.employee_management.DTO.Response.DailySubmitResponse;
import com.example.employee_management.Entity.DailySubmit;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

@Mapper(
		componentModel = "spring",
		uses = {UserMapper.class, ProjectMapper.class, TaskMapper.class},
		nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface DailyMapper {
	@Mapping(source = "weeklySubmit.id", target = "weeklySubmitId")
	DailySubmitResponse toDailySubmitResponse(DailySubmit dailySubmit);

	List<DailySubmitResponse> toDailySubmitResponseList(List<DailySubmit> dailySubmits);
}
