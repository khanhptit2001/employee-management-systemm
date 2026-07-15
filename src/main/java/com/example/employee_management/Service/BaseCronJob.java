package com.example.employee_management.Service;

import org.hibernate.id.AbstractUUIDGenerator;

public interface BaseCronJob {
    String getJobKey();
    void execute();
}
