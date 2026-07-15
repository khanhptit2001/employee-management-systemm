package com.example.employee_management.Service;

import com.example.employee_management.DTO.Request.EmailRequest;
import jakarta.mail.MessagingException;

public interface EmailService {
	void sendHtmlEmail(EmailRequest request)
			throws MessagingException;
}
