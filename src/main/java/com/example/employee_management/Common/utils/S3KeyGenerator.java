package com.example.employee_management.Common.utils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public class S3KeyGenerator {

    public static String generateKey(String prefix, String originalFileName) {
        String extension = "";
        if (originalFileName != null && originalFileName.contains(".")) {
            extension = originalFileName.substring(originalFileName.lastIndexOf(".")).toLowerCase();
        }

        String yearMonth = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM"));
        String uniqueId = UUID.randomUUID().toString();

        // submits/2026/08/4fa2e16d-39d2-43bb-a320-b0c6799042b3.pdf
        return String.format("%s/%s/%s%s", prefix, yearMonth, uniqueId, extension);
    }
}