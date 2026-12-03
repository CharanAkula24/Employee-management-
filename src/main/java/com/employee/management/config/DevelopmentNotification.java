package com.employee.management.config;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("dev")
public class DevelopmentNotification {

    public DevelopmentNotification() {
        System.out.println("Development Notification Service Loaded");
    }
}