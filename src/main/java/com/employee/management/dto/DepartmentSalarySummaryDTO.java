
package com.employee.management.dto;

public class DepartmentSalarySummaryDTO {

    private String department;
    private Long employeeCount;
    private Double totalSalary;
    private Double averageSalary;

    public DepartmentSalarySummaryDTO(
            String department,
            Long employeeCount,
            Double totalSalary,
            Double averageSalary) {

        this.department = department;
        this.employeeCount = employeeCount;
        this.totalSalary = totalSalary;
        this.averageSalary = averageSalary;
    }

    public String getDepartment() {
        return department;
    }

    public Long getEmployeeCount() {
        return employeeCount;
    }

    public Double getTotalSalary() {
        return totalSalary;
    }

    public Double getAverageSalary() {
        return averageSalary;
    }
}
