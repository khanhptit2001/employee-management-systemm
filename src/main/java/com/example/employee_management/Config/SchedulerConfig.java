package com.example.employee_management.Config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

@Configuration
public class SchedulerConfig {

    @Bean
    public ThreadPoolTaskScheduler taskScheduler() {
        ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();
        scheduler.setPoolSize(10); // Hỗ trợ lên tới 10 tiến trình chạy ngầm song song cùng lúc
        scheduler.setThreadNamePrefix("EnterpriseJob-");
        scheduler.initialize();
        return scheduler;
    }
}
