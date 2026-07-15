package com.example.employee_management.listener;

import com.example.employee_management.Event.SendEmailEvent;
import com.example.employee_management.Service.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class EmailListener {

    private final EmailService emailService;

    @Async("mailExecutor")
    @EventListener
    public void handleSendEmailEvent(SendEmailEvent event) {
        System.out.println("--> [EVENT LISTENER] Đang xử lý gửi mail trên Thread: " + Thread.currentThread().getName());
        try {
            // Gọi sang hàm sendHtmlEmail thuần túy (Hàm này giờ KHÔNG CẦN gắn @Async nữa)
            emailService.sendHtmlEmail(event.getEmailRequest());
        } catch (Exception e) {
            System.err.println("--> Lỗi gửi mail trong Listener: " + e.getMessage());
        }
    }
}
