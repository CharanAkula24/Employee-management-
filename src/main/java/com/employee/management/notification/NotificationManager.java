package com.employee.management.notification;

import org.springframework.stereotype.Service;

@Service
public class NotificationManager {

    private final NotificationService notificationService;

    public NotificationManager(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    public String notifyEmployee(String message) {

        return notificationService.sendNotification(message);
    }
}
