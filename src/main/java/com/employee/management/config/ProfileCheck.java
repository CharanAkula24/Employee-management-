package com.employee.management.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class ProfileCheck {

    @Value("${spring.application.name}")
    private String applicationName;

    @Value("${server.port}")
    private int serverPort;

    public ProfileCheck() {
        System.out.println("ProfileCheck bean created");
    }

    @jakarta.annotation.PostConstruct
    public void displayConfiguration() {
        System.out.println("Application: " + applicationName);
        System.out.println("Port: " + serverPort);
    }
}
