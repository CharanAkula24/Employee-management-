
package com.employee.management.util;

import com.employee.management.dto.EmployeeRequestDTO;
import com.employee.management.dto.EmployeeResponseDTO;
import com.employee.management.model.Department;
import com.employee.management.model.Employee;

public class EmployeeMapper {

    public static Employee toEmployee(
            EmployeeRequestDTO request,
            Long id,
            Department department) {

        Employee employee = new Employee();

        employee.setId(id);
        employee.setName(request.getName());
        employee.setEmail(request.getEmail());
        employee.setDepartment(department);
        employee.setSalary(request.getSalary());
        employee.setJoiningDate(request.getJoiningDate());

        return employee;
    }

    public static EmployeeResponseDTO toResponse(Employee employee) {

        EmployeeResponseDTO response = new EmployeeResponseDTO();

        response.setId(employee.getId());
        response.setName(employee.getName());
        response.setEmail(employee.getEmail());

        if (employee.getDepartment() != null) {
            response.setDepartment(
                    employee.getDepartment().getName()
            );
        }

        response.setSalary(employee.getSalary());
        response.setJoiningDate(employee.getJoiningDate());

        return response;
    }
}
