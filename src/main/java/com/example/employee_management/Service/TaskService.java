package com.example.employee_management.Service;

import com.example.employee_management.DTO.Request.TaskCreationRequest;
import com.example.employee_management.DTO.Response.PagedResponse;
import com.example.employee_management.DTO.Response.TaskResponse;
import com.example.employee_management.Entity.Task;

import java.util.UUID;

public interface TaskService {
    TaskResponse  createTask(TaskCreationRequest task);
    TaskResponse  updateTask(UUID taskId, TaskCreationRequest task);
    TaskResponse  deleteTask(UUID taskId);
    TaskResponse  getTask(UUID  taskId);
    PagedResponse<TaskResponse> getAllTasks(int page, int size, String sortBy, String sortDir,  String search);
}
