package com.example.employee_management.Mapper;

import com.example.employee_management.DTO.Request.TaskCreationRequest;
import com.example.employee_management.DTO.Response.TaskMinResponse;
import com.example.employee_management.DTO.Response.TaskResponse;
import com.example.employee_management.Entity.Task;
import org.mapstruct.Mapper;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
@SuppressWarnings("unused")
public interface TaskMapper {
    TaskMinResponse toTaskMinResponse(Task task);

    TaskResponse toTaskResponse(Task task);

    Task toEntity(TaskCreationRequest taskCreationRequest);

    List<TaskMinResponse> toTaskMinResponseList(List<Task> tasks);

    List<TaskResponse> toTaskResponseList(List<Task> tasks);
}
