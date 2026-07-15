package com.example.employee_management.Config;

import com.example.employee_management.Entity.CronSystemConfig;
import com.example.employee_management.Repository.CronSystemConfigRepository;
import com.example.employee_management.Scheduler.CronJobFactory;
import com.example.employee_management.Scheduler.DynamicSchedulerManager;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
@RequiredArgsConstructor
public class AppStartupListener implements ApplicationListener<ApplicationReadyEvent> {
    private final CronSystemConfigRepository configRepository;
    private final DynamicSchedulerManager schedulerManager;
    private final CronJobFactory cronJobFactory;

    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {
        System.out.println("--- [STARTUP LOG] Đang quét Database để tái thiết lập toàn bộ lịch trình ngầm... ---");

        List<CronSystemConfig> activeConfigs = configRepository.findAll();

        for (CronSystemConfig config : activeConfigs) {
            if (Boolean.TRUE.equals(config.getEnabled())) {
                try {
                    // Lấy chính xác Service nghiệp vụ từ Nhà máy Factory dựa vào tên jobKey trong DB
                    var targetJobService = cronJobFactory.getJob(config.getJobKey());

                    // Khôi phục nạp lại luồng chạy lên thanh RAM
                    schedulerManager.reschedule(
                            config.getJobKey(),
                            config.getCronExpression(),
                            config.getTimezone(),
                            targetJobService::execute
                    );
                } catch (Exception e) {
                    System.err.println("[STARTUP CRITICAL ERROR] Không thể khôi phục Job " + config.getJobKey() + ": " + e.getMessage());
                }
            }
        }
        System.out.println("--- [STARTUP LOG] Hệ thống chạy ngầm đã khôi phục trạng thái hoạt động bình thường. ---");
    }
}
