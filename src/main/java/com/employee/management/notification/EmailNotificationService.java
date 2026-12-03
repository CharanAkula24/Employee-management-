package com.employee.management.notification;

import org.springframework.stereotype.Service;

@Service
public class EmailNotificationService implements NotificationService {

    @Override
    public String sendNotification(String message) {

        return "Email notification sent: " + message;
    }
}
