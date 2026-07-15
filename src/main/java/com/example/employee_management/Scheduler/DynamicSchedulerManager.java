package com.example.employee_management.Scheduler;

import com.example.employee_management.Service.CronjobExecutorService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.scheduling.support.CronTrigger;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.TimeZone;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledFuture;

@Component
@RequiredArgsConstructor
public class DynamicSchedulerManager {
    private final ThreadPoolTaskScheduler taskScheduler;
    private final CronjobExecutorService executorService;

    private final Map<String, ScheduledFuture<?>> scheduledTasks = new ConcurrentHashMap<>();
    public void reschedule(String jobKey, String cronExpression, String timezone, Runnable businessLogic) {
        cancel(jobKey); // Hủy Thread chạy ngầm cũ của Job này (nếu có)

        // Bọc qua trọng tài để tính toán mili-giây và bẫy lỗi ghi log lịch sử
        Runnable task = () -> executorService.executeJob(jobKey, businessLogic);

        // Nạp giờ giấc kèm múi giờ động vào hệ thống luồng ngầm của Spring
        CronTrigger cronTrigger = new CronTrigger(cronExpression, TimeZone.getTimeZone(timezone).toZoneId());
        ScheduledFuture<?> scheduledTask = taskScheduler.schedule(task, cronTrigger);

        // Lưu vết lại vào bộ nhớ tạm để có thể điều khiển tắt/bật/sửa sau này
        scheduledTasks.put(jobKey, scheduledTask);
        System.out.println("[DYNAMIC ENGINE] Đã đẩy lên RAM thành công Job [" + jobKey + "] - Lịch: " + cronExpression);
    }

    public void cancel(String jobKey) {
        ScheduledFuture<?> scheduledTask = scheduledTasks.get(jobKey);
        if (scheduledTask != null) {
            scheduledTask.cancel(true); // Buộc dừng ngay lập tức luồng chạy
            scheduledTasks.remove(jobKey);
            System.out.println("[DYNAMIC ENGINE] Đã hủy Thread trên RAM của Job: " + jobKey);
        }
    }
}
