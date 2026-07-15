package com.example.employee_management.Config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

@Configuration
public class AsyncConfig {

    @Bean(name = "mailExecutor")
    public Executor mailExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5);       // Số lượng thread luôn duy trì
        executor.setMaxPoolSize(15);       // Tối đa đẻ thêm lên 15 thread lúc cao điểm
        executor.setQueueCapacity(100);    // Hàng đợi chứa tối đa 100 email chờ gửi
        executor.setThreadNamePrefix("MailThread-"); // Đặt tên để dễ debug log
        executor.initialize();
        return executor;
    }
}