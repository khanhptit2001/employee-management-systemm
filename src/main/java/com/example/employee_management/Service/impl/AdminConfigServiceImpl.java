package com.example.employee_management.Service.impl;

import com.example.employee_management.Entity.CronSystemConfig;
import com.example.employee_management.Entity.JobExecution;
import com.example.employee_management.Enum.ErrorCode;
import com.example.employee_management.Repository.CronSystemConfigRepository;
import com.example.employee_management.Repository.JobExecutionRepository;
import com.example.employee_management.Scheduler.CronJobFactory;
import com.example.employee_management.Scheduler.DynamicSchedulerManager;
import com.example.employee_management.Service.AdminConfigService;
import com.example.employee_management.Exception.AppException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminConfigServiceImpl implements AdminConfigService {
    private final CronSystemConfigRepository configRepository;
    private final JobExecutionRepository jobExecutionRepository;
    private final DynamicSchedulerManager schedulerManager;
    private final CronJobFactory cronJobFactory;

    @Override
    public void updateCronConfig( String jobKey, String cronExpression, String timezone, Boolean enabled) {
        // 1. Đồng bộ lưu trữ vĩnh viễn xuống Database vật lý
        CronSystemConfig config = configRepository.findByJobKey(jobKey)
                .orElse(CronSystemConfig.builder().jobKey(jobKey).build());
        config.setCronExpression(cronExpression);
        config.setTimezone(timezone);
        config.setEnabled(enabled);
        configRepository.save(config);

        // 2. Thao tác điều phối real-time thay đổi Thread trên thanh RAM ngay lập tức
        if (Boolean.TRUE.equals(enabled)) {
            var targetJobService = cronJobFactory.getJob(jobKey);
            schedulerManager.reschedule(jobKey, cronExpression, timezone, targetJobService::execute);
        } else {
            schedulerManager.cancel(jobKey);
        }
    }

    @Override
    public List<CronSystemConfig> getAllCronConfigs() {
        return configRepository.findAll();
    }

    @Override
    public CronSystemConfig getCronConfig(String jobKey) {
        return configRepository.findByJobKey(jobKey)
                .orElseThrow(() -> new AppException(ErrorCode.CRON_JOB_NOT_FOUND));
    }

    @Override
    public void deleteCronConfig(String jobKey) {
        CronSystemConfig config = configRepository.findByJobKey(jobKey)
                .orElseThrow(() -> new AppException(ErrorCode.CRON_JOB_NOT_FOUND));

        schedulerManager.cancel(jobKey);
        configRepository.delete(config);
    }

    @Override
    public Page<JobExecution> getCronJobHistory(String jobKey, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "startTime"));
        if (jobKey != null && !jobKey.isBlank()) {
            return jobExecutionRepository.findByJobKeyOrderByStartTimeDesc(jobKey, pageable);
        }
        return jobExecutionRepository.findAllByOrderByStartTimeDesc(pageable);
    }

}
