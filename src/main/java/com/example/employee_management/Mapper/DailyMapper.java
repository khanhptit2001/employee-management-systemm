package com.example.employee_management.Mapper;

import com.example.employee_management.DTO.Response.DailySubmitResponse;
import com.example.employee_management.DTO.Response.SubmitAttachmentResponse;
import com.example.employee_management.Entity.DailySubmit;
import com.example.employee_management.Entity.SubmitAttachment;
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
	@Mapping(source = "attachments", target = "attachments")
	DailySubmitResponse toDailySubmitResponse(DailySubmit dailySubmit);

	List<DailySubmitResponse> toDailySubmitResponseList(List<DailySubmit> dailySubmits);

	@Mapping(source = "fileKey", target = "objectKey")
	@Mapping(source = "fileType", target = "contentType")
	SubmitAttachmentResponse toSubmitAttachmentResponse(SubmitAttachment attachment);

	List<SubmitAttachmentResponse> toSubmitAttachmentResponseList(List<SubmitAttachment> attachments);
}
