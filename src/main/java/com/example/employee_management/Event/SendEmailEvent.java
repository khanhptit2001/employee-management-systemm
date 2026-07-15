package com.example.employee_management.Event;

import com.example.employee_management.DTO.Request.EmailRequest;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@RequiredArgsConstructor
public class SendEmailEvent {
    private final EmailRequest emailRequest;
}
