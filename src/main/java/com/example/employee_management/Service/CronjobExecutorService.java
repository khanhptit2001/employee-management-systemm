package com.example.employee_management.Service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;


public interface CronjobExecutorService {
    void executeJob(String jobKey, Runnable businessLogic);
}
