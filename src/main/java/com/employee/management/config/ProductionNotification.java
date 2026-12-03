package com.employee.management.config;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("prod")
public class ProductionNotification {

    public ProductionNotification() {
        System.out.println("Production Notification Service Loaded");
    }
}