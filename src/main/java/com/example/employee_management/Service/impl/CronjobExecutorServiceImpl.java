package com.example.employee_management.Service.impl;

import com.example.employee_management.Entity.JobExecution;
import com.example.employee_management.Enum.JobExecutionStatus;
import com.example.employee_management.Repository.CronSystemConfigRepository;
import com.example.employee_management.Repository.JobExecutionRepository;
import com.example.employee_management.Service.CronjobExecutorService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class CronjobExecutorServiceImpl implements CronjobExecutorService {
    private final JobExecutionRepository jobExecutionRepository;

    @Override
    public void executeJob(String jobKey, Runnable businessLogic) {
        JobExecution jobExecution = JobExecution.builder()
                .jobKey(jobKey)
                .startTime(LocalDateTime.now())
                .status(JobExecutionStatus.RUNNING)
                .build();

        long startMs = System.currentTimeMillis();

        try {
            // Execute the business logic
            businessLogic.run();

            // Update job execution status to SUCCESS
            jobExecution.setStatus(JobExecutionStatus.SUCCESS);
        } catch (Exception e) {
            // Update job execution status to FAILED
            jobExecution.setStatus(JobExecutionStatus.FAILED);
            System.err.println("Lỗi thực thi Job " + jobKey + ": " + e.getMessage());
        } finally {
            long endMs = System.currentTimeMillis();
            jobExecution.setEndTime(LocalDateTime.now());
            jobExecution.setDurationMs(endMs - startMs);

            // Save the job execution record to the database
            jobExecutionRepository.save(jobExecution);
        }
    }
}
