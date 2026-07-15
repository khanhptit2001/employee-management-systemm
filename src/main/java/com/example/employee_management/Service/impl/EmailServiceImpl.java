package com.example.employee_management.Service.impl;

import com.example.employee_management.DTO.Request.EmailRequest;
import com.example.employee_management.Service.EmailService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.spring6.SpringTemplateEngine;

@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    private final SpringTemplateEngine templateEngine;

    @Override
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
}