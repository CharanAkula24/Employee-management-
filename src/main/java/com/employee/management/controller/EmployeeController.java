
package com.employee.management.controller;

import com.employee.management.annotation.RequirePermission;
import com.employee.management.dto.DepartmentSalarySummaryDTO;
import com.employee.management.dto.EmployeeSummaryProjection;
import com.employee.management.dto.EmployeeRequestDTO;
import com.employee.management.dto.EmployeeResponseDTO;
import com.employee.management.service.EmployeeService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    // 1. Create Employee
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<EmployeeResponseDTO> createEmployee(
            @Valid @RequestBody EmployeeRequestDTO request) {

        EmployeeResponseDTO response =
                employeeService.createEmployee(request);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // 2. Get All Employees
    @RequirePermission("EMPLOYEE_READ")
    @GetMapping
    public ResponseEntity<List<EmployeeResponseDTO>> getAllEmployees() {
        return ResponseEntity.ok(employeeService.getAllEmployees());
    }

    // 3. Get Employee By ID
    @GetMapping("/{id}")
    public ResponseEntity<EmployeeResponseDTO> getEmployeeById(
            @PathVariable Long id) {

        return ResponseEntity.ok(employeeService.getEmployeeById(id));
    }

    // 4. Full Employee Update (PUT)
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<EmployeeResponseDTO> updateEmployee(
            @PathVariable Long id,
            @Valid @RequestBody EmployeeRequestDTO request) {

        return ResponseEntity.ok(
                employeeService.updateEmployee(id, request));
    }

    // 5. Partial Employee Update (PATCH)
    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}/salary")
    public ResponseEntity<EmployeeResponseDTO> updateSalary(
            @PathVariable Long id,
            @RequestBody Map<String, Double> request) {

        if (request == null || request.get("salary") == null) {
            throw new IllegalArgumentException("Salary is required");
        }

        Double salary = request.get("salary");

        if (!Double.isFinite(salary) || salary <= 0) {
            throw new IllegalArgumentException(
                    "Salary must be a finite number greater than zero");
        }

        return ResponseEntity.ok(
                employeeService.updateEmployeeSalary(id, salary));
    }

    // 6. Delete Employee
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEmployee(
            @PathVariable Long id) {

        employeeService.deleteEmployee(id);

        return ResponseEntity.noContent().build();
    }

    // 7. Find Employees By Department
    @GetMapping("/department/{department}")
    public ResponseEntity<List<EmployeeResponseDTO>> getEmployeesByDepartment(
            @PathVariable String department) {

        return ResponseEntity.ok(
                employeeService.getEmployeesByDepartment(department));
    }

    // 8. Find Employees With Salary Greater Than
    @GetMapping("/salary/greater-than")
    public ResponseEntity<List<EmployeeResponseDTO>> getEmployeesBySalaryGreaterThan(
            @RequestParam double amount) {

        return ResponseEntity.ok(
                employeeService.getEmployeesBySalaryGreaterThan(amount));
    }

    // 9. Dynamic Search Using JPA Specifications
    @GetMapping("/search")
    public ResponseEntity<Page<EmployeeResponseDTO>> searchEmployees(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) Double minSalary,
            @RequestParam(required = false) Double maxSalary,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "ASC") String direction) {

        return ResponseEntity.ok(
                employeeService.searchEmployees(
                        name,
                        email,
                        department,
                        minSalary,
                        maxSalary,
                        page,
                        size,
                        sortBy,
                        direction
                )
        );
    }

    // 10. Find Employees Within Salary Range
    @GetMapping("/salary/range")
    public ResponseEntity<List<EmployeeResponseDTO>> getEmployeesBySalaryRange(
            @RequestParam double min,
            @RequestParam double max) {

        return ResponseEntity.ok(
                employeeService.getEmployeesBySalaryRange(min, max));
    }

    // 11. Find Employees Using Custom JPQL
    @GetMapping("/jpql/department")
    public ResponseEntity<List<EmployeeResponseDTO>> getEmployeesUsingJPQL(
            @RequestParam String department) {

        return ResponseEntity.ok(
                employeeService.getEmployeesUsingJPQL(department));
    }

    // 12. JPQL Named Parameter Search
    @GetMapping("/jpql/named")
    public ResponseEntity<List<EmployeeResponseDTO>> getEmployeesByNamedParameters(
            @RequestParam String department,
            @RequestParam double salary) {

        return ResponseEntity.ok(
                employeeService.getEmployeesByDepartmentAndMinimumSalary(
                        department, salary));
    }

    // 13. JPQL Positional Parameter Search
    @GetMapping("/jpql/positional")
    public ResponseEntity<List<EmployeeResponseDTO>> getEmployeesByPositionalParameters(
            @RequestParam String department,
            @RequestParam double salary) {

        return ResponseEntity.ok(
                employeeService.getEmployeesByDepartmentAndSalaryPosition(
                        department, salary));
    }

    // 14. OR operator
    @GetMapping("/jpql/or")
    public ResponseEntity<List<EmployeeResponseDTO>> getEmployeesByTwoDepartments(
            @RequestParam String department1,
            @RequestParam String department2) {

        return ResponseEntity.ok(
                employeeService.getEmployeesByTwoDepartments(
                        department1, department2));
    }

    // 15. BETWEEN operator
    @GetMapping("/jpql/between")
    public ResponseEntity<List<EmployeeResponseDTO>> getEmployeesBySalaryRangeJPQL(
            @RequestParam double minSalary,
            @RequestParam double maxSalary) {

        return ResponseEntity.ok(
                employeeService.getEmployeesBySalaryRangeJPQL(
                        minSalary, maxSalary));
    }

    // 16. LIKE operator
    @GetMapping("/jpql/like")
    public ResponseEntity<List<EmployeeResponseDTO>> searchEmployeesByKeyword(
            @RequestParam String keyword) {

        return ResponseEntity.ok(
                employeeService.searchEmployeesByKeyword(keyword));
    }

    // 17. IN operator
    @GetMapping("/jpql/in")
    public ResponseEntity<List<EmployeeResponseDTO>> getEmployeesByDepartments(
            @RequestParam List<String> departments) {

        return ResponseEntity.ok(
                employeeService.getEmployeesByDepartments(departments));
    }

    // 18. Count Employees by Department
    @GetMapping("/jpql/count")
    public ResponseEntity<Long> countEmployeesByDepartment(
            @RequestParam String department) {

        return ResponseEntity.ok(
                employeeService.countEmployeesByDepartment(department));
    }

    // 19. Calculate Total Salary
    @GetMapping("/jpql/aggregate/total-salary")
    public ResponseEntity<Double> getTotalSalary() {
        return ResponseEntity.ok(employeeService.getTotalSalary());
    }

    // 20. Calculate Average Salary
    @GetMapping("/jpql/aggregate/average-salary")
    public ResponseEntity<Double> getAverageSalary() {
        return ResponseEntity.ok(employeeService.getAverageSalary());
    }

    // 21. Find Minimum Salary
    @GetMapping("/jpql/aggregate/minimum-salary")
    public ResponseEntity<Double> getMinimumSalary() {
        return ResponseEntity.ok(employeeService.getMinimumSalary());
    }

    // 22. Find Maximum Salary
    @GetMapping("/jpql/aggregate/maximum-salary")
    public ResponseEntity<Double> getMaximumSalary() {
        return ResponseEntity.ok(employeeService.getMaximumSalary());
    }

    // 23. JPQL UPDATE EMPLOYEE SALARY
    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/jpql/update-salary")
    public ResponseEntity<String> updateEmployeeSalaryUsingJPQL(
            @RequestParam Long id,
            @RequestParam double salary) {

        int updatedRecords =
                employeeService.updateEmployeeSalaryUsingJPQL(id, salary);

        if (updatedRecords == 0) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(
                "Employee salary updated successfully. Records updated: "
                        + updatedRecords);
    }

    // 24. JPQL DELETE EMPLOYEES BY DEPARTMENT
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/jpql/delete-department")
    public ResponseEntity<String> deleteEmployeesByDepartmentUsingJPQL(
            @RequestParam String department) {

        int deletedRecords =
                employeeService.deleteEmployeesByDepartmentUsingJPQL(department);

        if (deletedRecords == 0) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(
                "Employees deleted successfully. Records deleted: "
                        + deletedRecords);
    }

    // 25. SORT EMPLOYEES
    @GetMapping("/sort")
    public ResponseEntity<List<EmployeeResponseDTO>> getAllEmployeesSorted(
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "ASC") String direction) {

        return ResponseEntity.ok(
                employeeService.getAllEmployeesSorted(sortBy, direction));
    }

    // 26. PAGINATE EMPLOYEE RECORDS
    @GetMapping("/page")
    public ResponseEntity<Page<EmployeeResponseDTO>> getEmployeesWithPagination(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {

        return ResponseEntity.ok(
                employeeService.getEmployeesWithPagination(page, size));
    }

    // 27. GROUP BY
    @GetMapping("/jpql/group-by")
    public ResponseEntity<List<DepartmentSalarySummaryDTO>> getDepartmentSalarySummary() {
        return ResponseEntity.ok(employeeService.getDepartmentSalarySummary());
    }

    // 28. HAVING
    @GetMapping("/jpql/having")
    public ResponseEntity<List<DepartmentSalarySummaryDTO>> getDepartmentsWithTotalSalaryAbove(
            @RequestParam double minimumTotalSalary) {

        return ResponseEntity.ok(
                employeeService.getDepartmentsWithTotalSalaryAbove(minimumTotalSalary));
    }

    // 29. Native SQL Department Summary
    @GetMapping("/native/department-summary")
    public ResponseEntity<List<EmployeeSummaryProjection>>
    getEmployeeSummaryByDepartment(
            @RequestParam String department) {

        return ResponseEntity.ok(
                employeeService.getEmployeeSummaryByDepartment(department));
    }

    // 30. Transfer Employee to Another Department
    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}/transfer")
    public ResponseEntity<EmployeeResponseDTO> transferEmployee(
            @PathVariable Long id,
            @RequestParam String targetDepartment) {

        return ResponseEntity.ok(
                employeeService.transferEmployeeToDepartment(
                        id, targetDepartment));
    }
}
