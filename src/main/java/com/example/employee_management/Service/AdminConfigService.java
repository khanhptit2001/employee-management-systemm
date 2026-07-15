package com.example.employee_management.Service;

import com.example.employee_management.Entity.CronSystemConfig;
import com.example.employee_management.Entity.JobExecution;
import org.springframework.data.domain.Page;

import java.util.List;

public interface AdminConfigService {
    void updateCronConfig( String jobKey, String cronExpression, String timezone, Boolean enabled);
    List<CronSystemConfig> getAllCronConfigs();
    CronSystemConfig getCronConfig(String jobKey);
    void deleteCronConfig(String jobKey);
    Page<JobExecution> getCronJobHistory(String jobKey, int page, int size);
}
