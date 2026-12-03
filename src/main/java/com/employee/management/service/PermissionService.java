package com.employee.management.service;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class PermissionService {

    private static final Map<String, List<String>> ROLE_PERMISSIONS = Map.of(
            "ADMIN", List.of(
                    "EMPLOYEE_READ",
                    "EMPLOYEE_CREATE",
                    "EMPLOYEE_UPDATE",
                    "EMPLOYEE_DELETE"
            ),
            "EMPLOYEE", List.of(
                    "EMPLOYEE_READ"
            )
    );

    public List<String> getPermissions(String role) {
        return ROLE_PERMISSIONS.getOrDefault(role, List.of());
    }
}