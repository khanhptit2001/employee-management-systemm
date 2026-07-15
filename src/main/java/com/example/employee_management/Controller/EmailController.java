package com.example.employee_management.Controller;

import com.example.employee_management.Service.EmailService;
import com.example.employee_management.Service.impl.ReminderServiceImpl;
import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/email")
@RequiredArgsConstructor
public class EmailController {
    private final EmailService emailService;
    private final ReminderServiceImpl reminderService;
    @GetMapping("/test")
    public ResponseEntity<String> test()
            throws MessagingException {
        System.out.println("--> Thread chính (Tomcat) nhận request: " + Thread.currentThread().getName());
        reminderService.execute();
        System.out.println("--> Thread chính lập tức phản hồi cho người dùng.");
        return ResponseEntity.ok("Đã kích hoạt gửi mail ngầm!");
    }
}
