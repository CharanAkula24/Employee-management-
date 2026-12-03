package com.employee.management.config;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Component;

@Component
public class BeanLifecycleDemo {

    public BeanLifecycleDemo() {
        System.out.println("1. Constructor executed");
    }

    @PostConstruct
    public void init() {
        System.out.println("2. Bean initialized");
    }

    @PreDestroy
    public void destroy() {
        System.out.println("3. Bean destroyed");
    }
}
