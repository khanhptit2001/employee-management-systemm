package com.example.employee_management.listener;

import com.example.employee_management.Event.SendEmailEvent;
import com.example.employee_management.Service.EmailService;
import jakarta.mail.MessagingException;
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
    public void handleSendEmailEvent(SendEmailEvent event) throws MessagingException {
        System.out.println("--> [EVENT LISTENER] Đang xử lý gửi mail trên Thread: " + Thread.currentThread().getName());
        emailService.sendHtmlEmail(event.getEmailRequest());
    }
}
