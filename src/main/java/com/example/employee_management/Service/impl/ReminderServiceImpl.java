package com.example.employee_management.Service.impl;

import com.example.employee_management.DTO.Request.EmailRequest;
import com.example.employee_management.Entity.User;
import com.example.employee_management.Event.SendEmailEvent;
import com.example.employee_management.Repository.UserRepository;
import com.example.employee_management.Service.BaseCronJob;
import com.example.employee_management.Service.EmailService;
import jakarta.mail.MessagingException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;

import java.time.LocalDate;
import java.util.List;

@RequiredArgsConstructor
@Service
public class ReminderServiceImpl implements BaseCronJob {
    private final UserRepository  userRepository;
    private final EmailService emailService;
    private final Environment environment;
    private final ApplicationEventPublisher eventPublisher;
    @Override
    public String getJobKey() {
        return "REMIND_DAILY_SUBMIT_JOB";
    }

    @Override
    @Transactional
    public void execute() {
        System.out.println(">>> JOB CHẠY BỞI PORT: " + environment.getProperty("local.server.port"));
        LocalDate today = LocalDate.now();
        List<User> usersList = userRepository.findEmployeeMissingDailySubmit(today);
        if (usersList.isEmpty()) {
            System.out.println("[INFO] Tuyệt vời! Tất cả nhân viên đã submit daily.");
            return;
        }

        // 2. Duyệt qua danh sách và gửi "nhắc nhở"
        System.out.println("[WARNING] Phát hiện " + usersList.size() + " nhân viên chưa submit daily:");
        usersList.forEach(user -> {
            String email = user.getEmail();
            Context context = new Context();

            context.setVariable(
                    "name",
                    user.getEmail().substring(0, user.getEmail().indexOf("@")));

            context.setVariable(
                    "submitLink",
                    "http://localhost:3001/#/employee/daily-report");

            EmailRequest request =
                    EmailRequest.builder()
                            .to(user.getEmail())
                            .subject("Daily Reminder")
                            .template("email/remind-daily")
                            .context(context)
                            .build();
//            try {
//                emailService.sendHtmlEmail(request);
//
//            } catch (MessagingException e) {
//                throw new RuntimeException(e);
//            }
            SendEmailEvent event = new SendEmailEvent(request);
            eventPublisher.publishEvent(event);

            System.out.println("[REMINDER] Đã bắn Event gửi mail cho: " + request.getTo() + Thread.currentThread().getName());
        });
    }
}
