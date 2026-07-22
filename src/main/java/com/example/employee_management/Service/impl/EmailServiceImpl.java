package com.example.employee_management.Service.impl;

import com.example.employee_management.DTO.Request.EmailRequest;
import com.example.employee_management.Service.EmailService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.thymeleaf.spring6.SpringTemplateEngine;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    private final SpringTemplateEngine templateEngine;

    @Override
    @Retryable(
            retryFor = { Exception.class },
            maxAttempts = 3,
            backoff = @Backoff(delay = 2000, multiplier = 2) // Lần 1 chờ 2s, lần 2 chờ 4s
    )
    public void sendHtmlEmail(EmailRequest request)
            throws MessagingException {

        String html = templateEngine.process(
                request.getTemplate(),
                request.getContext());

        MimeMessage message =
                mailSender.createMimeMessage();

        MimeMessageHelper helper =
                new MimeMessageHelper(message, true);

        helper.setTo(request.getTo());
        helper.setSubject(request.getSubject());
        helper.setText(html, true);

        mailSender.send(message);
        System.out.println("--> Gửi mail thành công trên Thread: " + Thread.currentThread().getName());
    }
    @Recover
    public void recover(Exception e, EmailRequest request) {
        System.err.println("--> [RECOVER] Gửi mail thất bại hoàn toàn sau 3 lần retry. Lỗi: " + e.getMessage());
        System.out.println("--> Tiến hành lưu mail bị lỗi vào DB cho email: " + request.getTo());

        System.err.println("--> [RECOVER] Gửi mail thất bại sau 3 lần retry: " + e.getMessage());

        // Bóc tách dữ liệu từ Context ra thành String để phục vụ demo
        String contextString = "";
        if (request.getContext() != null) {
            Map<String, Object> map = new HashMap<>();
            for (String name : request.getContext().getVariableNames()) {
                map.put(name, request.getContext().getVariable(name));
            }
            contextString = map.toString(); // Chuyển thành chuỗi dạng {key=value}
        }

    }
}