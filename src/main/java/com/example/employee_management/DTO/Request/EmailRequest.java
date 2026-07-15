package com.example.employee_management.DTO.Request;

import lombok.Builder;
import lombok.Data;
import org.thymeleaf.context.Context;

@Data
@Builder
public class EmailRequest {

    private String to;

    private String subject;

    private String template;

    private Context context;

}
