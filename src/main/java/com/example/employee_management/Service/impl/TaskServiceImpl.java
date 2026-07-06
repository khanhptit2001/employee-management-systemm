package com.example.employee_management.Service.impl;

import com.example.employee_management.DTO.Request.TaskCreationRequest;
import com.example.employee_management.DTO.Response.PagedResponse;
import com.example.employee_management.DTO.Response.TaskResponse;
import com.example.employee_management.Entity.Task;
import com.example.employee_management.Enum.ErrorCode;
import com.example.employee_management.Exception.AppException;
import com.example.employee_management.Mapper.TaskMapper;
import com.example.employee_management.Repository.TaskRepository;
import com.example.employee_management.Service.TaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TaskServiceImpl implements TaskService {
    private final TaskRepository taskRepository;
    private final TaskMapper taskMapper;

    @Override
    public TaskResponse createTask(TaskCreationRequest request) {
        if (taskRepository.existsByTaskNameIgnoreCase(request.getTaskName().trim())) {
            throw new AppException(ErrorCode.TASK_EXIST);
        }

        Task task = taskMapper.toEntity(request);
        task.setTaskName(request.getTaskName().trim());
        task.setActive(request.getActive() == null ? true : request.getActive());

        Task savedTask = taskRepository.save(task);
        return taskMapper.toTaskResponse(savedTask);
    }

    @Override
    public TaskResponse updateTask(UUID id, TaskCreationRequest request) {
        Task existingTask = taskRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.TASK_NOT_FOUND));

        String newName = request.getTaskName().trim();
        if (!existingTask.getTaskName().equalsIgnoreCase(newName)
                && taskRepository.existsByTaskNameIgnoreCase(newName)) {
            throw new AppException(ErrorCode.TASK_EXIST);
        }

        existingTask.setTaskName(newName);
        existingTask.setActive(request.getActive() != null && request.getActive());

        Task updatedTask = taskRepository.save(existingTask);
        return taskMapper.toTaskResponse(updatedTask);
    }

    @Override
    public TaskResponse deleteTask(UUID id) {
        Task existingTask = taskRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.TASK_NOT_FOUND));

        if (!taskRepository.existsById(id)) {
            throw new AppException(ErrorCode.TASK_NOT_FOUND);
        }
        taskRepository.deleteById(id);
        return taskMapper.toTaskResponse(existingTask);
    }

    @Override
    public TaskResponse getTask(UUID id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.TASK_NOT_FOUND));

        return taskMapper.toTaskResponse(task);
    }

    @Override
    public PagedResponse<TaskResponse> getAllTasks(int page, int size, String sortBy, String sortDir, String search) {
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name())
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Task> taskPage;
        if (search != null && !search.trim().isEmpty()) {
            taskPage = taskRepository.findByTaskNameContainingIgnoreCase(search.trim(), pageable);
        } else {
            taskPage = taskRepository.findAll(pageable);
        }

        List<TaskResponse> content = taskPage.getContent().stream()
                .map(taskMapper::toTaskResponse)
                .toList();

        return PagedResponse.<TaskResponse>builder()
                .content(content)
                .page(taskPage.getNumber())
                .size(taskPage.getSize())
                .totalElements(taskPage.getTotalElements())
                .totalPages(taskPage.getTotalPages())
                .last(taskPage.isLast())
                .build();
    }
}
