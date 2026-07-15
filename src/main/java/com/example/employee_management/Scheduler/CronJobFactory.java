package com.example.employee_management.Scheduler;

import com.example.employee_management.Service.BaseCronJob;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class CronJobFactory {
    private final Map<String, BaseCronJob> jobRegistry = new ConcurrentHashMap<>();

    // Cơ chế Dependency Injection tự động nạp tất cả Class có "implements BaseCronJob" vào Map
    @Autowired
    public CronJobFactory(List<BaseCronJob> cronJobs) {
        cronJobs.forEach(job -> jobRegistry.put(job.getJobKey(), job));
    }

    public BaseCronJob getJob(String jobKey) {
        BaseCronJob job = jobRegistry.get(jobKey);
        if (job == null) {
            throw new IllegalArgumentException("Hệ thống chưa đăng ký Class xử lý nghiệp vụ cho job_key: " + jobKey);
        }
        return job;
    }
}
