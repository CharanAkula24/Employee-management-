
package com.employee.management.service;

import com.employee.management.dto.DepartmentSalarySummaryDTO;
import com.employee.management.dto.EmployeeRequestDTO;
import com.employee.management.dto.EmployeeResponseDTO;
import com.employee.management.dto.EmployeeSummaryProjection;

import com.employee.management.exception.DuplicateResourceException;
import com.employee.management.exception.ResourceNotFoundException;

import com.employee.management.model.Department;
import com.employee.management.model.Employee;

import com.employee.management.repository.DepartmentRepository;
import com.employee.management.repository.EmployeeRepository;

import com.employee.management.util.EmployeeMapper;
import com.employee.management.specification.EmployeeSpecification;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;

import java.util.List;
import java.util.Locale;

@Service
@Transactional
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;

    public EmployeeService(
            EmployeeRepository employeeRepository,
            DepartmentRepository departmentRepository) {

        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
    }

    // Find an existing department by name

    private Department getDepartmentOrThrow(String departmentName) {

        if (departmentName == null || departmentName.isBlank()) {
            throw new IllegalArgumentException(
                    "Department cannot be empty");
        }

        return departmentRepository
                .findByNameIgnoreCase(departmentName.trim())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Department not found: " + departmentName));
    }

    // 1. Create Employee

    @CacheEvict(cacheNames = {"employees", "employeeById"}, allEntries = true)
    public EmployeeResponseDTO createEmployee(EmployeeRequestDTO request) {

        if (!Double.isFinite(request.getSalary())
                || request.getSalary() <= 0) {
            throw new IllegalArgumentException(
                    "Salary must be greater than zero");
        }

        if (employeeRepository.existsByEmailIgnoreCase(
                request.getEmail())) {
            throw new DuplicateResourceException(
                    "Employee with this email already exists: "
                            + request.getEmail());
        }

        Department department =
                getDepartmentOrThrow(request.getDepartment());

        Employee employee =
                EmployeeMapper.toEmployee(request, null, department);

        Employee savedEmployee = employeeRepository.save(employee);

        return EmployeeMapper.toResponse(savedEmployee);
    }

    // 2. Get All Employees - N+1 Optimized

    @Cacheable(value = "employees")
    @Transactional(readOnly = true)
    public List<EmployeeResponseDTO> getAllEmployees() {

        return employeeRepository.findAllWithDepartment()
                .stream()
                .map(EmployeeMapper::toResponse)
                .toList();
    }

    // 3. Get Employee By ID

    @Cacheable(value = "employeeById", key = "#id")
    @Transactional(readOnly = true)
    public EmployeeResponseDTO getEmployeeById(Long id) {

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Employee not found with ID: " + id));

        return EmployeeMapper.toResponse(employee);
    }

    // 4. Full Employee Update

    @CacheEvict(cacheNames = {"employees", "employeeById"}, allEntries = true)
    public EmployeeResponseDTO updateEmployee(
            Long id, EmployeeRequestDTO request) {

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Employee not found with ID: " + id));

        if (!Double.isFinite(request.getSalary())
                || request.getSalary() <= 0) {
            throw new IllegalArgumentException(
                    "Salary must be greater than zero");
        }

        if (employeeRepository.existsByEmailIgnoreCaseAndIdNot(
                request.getEmail(), id)) {
            throw new DuplicateResourceException(
                    "Another employee already uses this email: "
                            + request.getEmail());
        }

        Department department =
                getDepartmentOrThrow(request.getDepartment());

        employee.setName(request.getName());
        employee.setEmail(request.getEmail());
        employee.setDepartment(department);
        employee.setSalary(request.getSalary());
        employee.setJoiningDate(request.getJoiningDate());

        Employee updatedEmployee = employeeRepository.save(employee);

        return EmployeeMapper.toResponse(updatedEmployee);
    }

    // 5. Partial Employee Update

    @CacheEvict(cacheNames = {"employees", "employeeById"}, allEntries = true)
    public EmployeeResponseDTO updateEmployeeSalary(
            Long id, double salary) {

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Employee not found with ID: " + id));

        if (!Double.isFinite(salary) || salary <= 0) {
            throw new IllegalArgumentException(
                    "Salary must be a finite number greater than zero");
        }

        employee.setSalary(salary);

        return EmployeeMapper.toResponse(
                employeeRepository.save(employee));
    }

    // 6. Delete Employee

    @CacheEvict(cacheNames = {"employees", "employeeById"}, allEntries = true)
    public void deleteEmployee(Long id) {

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Employee not found with ID: " + id));

        employeeRepository.delete(employee);
    }

    // 7. Find Employees By Department

    @Transactional(readOnly = true)
    public List<EmployeeResponseDTO> getEmployeesByDepartment(
            String department) {

        return employeeRepository
                .findByDepartment_NameIgnoreCase(department)
                .stream()
                .map(EmployeeMapper::toResponse)
                .toList();
    }

    // 8. Find Employees With Salary Greater Than

    @Transactional(readOnly = true)
    public List<EmployeeResponseDTO> getEmployeesBySalaryGreaterThan(
            double salary) {

        return employeeRepository.findBySalaryGreaterThan(salary)
                .stream()
                .map(EmployeeMapper::toResponse)
                .toList();
    }

    // 9. Search Employees By Name

    @Transactional(readOnly = true)
    public List<EmployeeResponseDTO> searchEmployeesByName(String name) {

        return employeeRepository.findByNameContainingIgnoreCase(name)
                .stream()
                .map(EmployeeMapper::toResponse)
                .toList();
    }

    // 10. Find Employees Within Salary Range

    @Transactional(readOnly = true)
    public List<EmployeeResponseDTO> getEmployeesBySalaryRange(
            double min, double max) {

        if (!Double.isFinite(min) || !Double.isFinite(max)
                || min < 0 || max < 0 || min > max) {
            throw new IllegalArgumentException("Invalid salary range");
        }

        return employeeRepository.findBySalaryBetween(min, max)
                .stream()
                .map(EmployeeMapper::toResponse)
                .toList();
    }

    // 11. Custom JPQL

    @Transactional(readOnly = true)
    public List<EmployeeResponseDTO> getEmployeesUsingJPQL(
            String department) {

        return employeeRepository.findEmployeesUsingJPQL(department)
                .stream()
                .map(EmployeeMapper::toResponse)
                .toList();
    }

    // 12. JPQL Named Parameters

    @Transactional(readOnly = true)
    public List<EmployeeResponseDTO> getEmployeesByDepartmentAndMinimumSalary(
            String department, double salary) {

        return employeeRepository
                .findByDepartmentAndMinimumSalary(department, salary)
                .stream()
                .map(EmployeeMapper::toResponse)
                .toList();
    }

    // 13. JPQL Positional Parameters

    @Transactional(readOnly = true)
    public List<EmployeeResponseDTO> getEmployeesByDepartmentAndSalaryPosition(
            String department, double salary) {

        return employeeRepository
                .findByDepartmentAndSalaryPosition(department, salary)
                .stream()
                .map(EmployeeMapper::toResponse)
                .toList();
    }

    // 14. Find Employees in Two Departments (OR)

    @Transactional(readOnly = true)
    public List<EmployeeResponseDTO> getEmployeesByTwoDepartments(
            String department1, String department2) {

        return employeeRepository
                .findByTwoDepartments(department1, department2)
                .stream()
                .map(EmployeeMapper::toResponse)
                .toList();
    }

    // 15. Salary Range Using BETWEEN

    @Transactional(readOnly = true)
    public List<EmployeeResponseDTO> getEmployeesBySalaryRangeJPQL(
            double minSalary, double maxSalary) {

        return employeeRepository
                .findEmployeesBySalaryRange(minSalary, maxSalary)
                .stream()
                .map(EmployeeMapper::toResponse)
                .toList();
    }

    // 16. Search Employees Using LIKE

    @Transactional(readOnly = true)
    public List<EmployeeResponseDTO> searchEmployeesByKeyword(
            String keyword) {

        return employeeRepository.searchEmployeesByKeyword(keyword)
                .stream()
                .map(EmployeeMapper::toResponse)
                .toList();
    }

    // 17. Find Employees in Multiple Departments (IN)

    @Transactional(readOnly = true)
    public List<EmployeeResponseDTO> getEmployeesByDepartments(
            List<String> departments) {

        if (departments == null || departments.isEmpty()) {
            throw new IllegalArgumentException(
                    "At least one department is required");
        }

        List<String> normalizedDepartments = departments.stream()
                .filter(name -> name != null && !name.isBlank())
                .map(name -> name.trim().toLowerCase(Locale.ROOT))
                .toList();

        if (normalizedDepartments.isEmpty()) {
            throw new IllegalArgumentException(
                    "At least one valid department is required");
        }

        return employeeRepository
                .findEmployeesByDepartments(normalizedDepartments)
                .stream()
                .map(EmployeeMapper::toResponse)
                .toList();
    }

    // 18. Count Employees by Department

    @Transactional(readOnly = true)
    public long countEmployeesByDepartment(String department) {

        return employeeRepository
                .countByDepartment_NameIgnoreCase(department);
    }

    // 19. Calculate Total Salary

    @Transactional(readOnly = true)
    public Double getTotalSalary() {
        return employeeRepository.calculateTotalSalary();
    }

    // 20. Calculate Average Salary

    @Transactional(readOnly = true)
    public Double getAverageSalary() {
        return employeeRepository.calculateAverageSalary();
    }

    // 21. Minimum Salary

    @Transactional(readOnly = true)
    public Double getMinimumSalary() {
        return employeeRepository.findMinimumSalary();
    }

    // 22. Maximum Salary

    @Transactional(readOnly = true)
    public Double getMaximumSalary() {
        return employeeRepository.findMaximumSalary();
    }

    // 23. JPQL Update Salary

    @CacheEvict(cacheNames = {"employees", "employeeById"}, allEntries = true)
    @Transactional
    public int updateEmployeeSalaryUsingJPQL(Long id, double salary) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "Employee ID must be a positive number");
        }

        if (!Double.isFinite(salary) || salary <= 0) {
            throw new IllegalArgumentException(
                    "Salary must be greater than zero");
        }

        if (!employeeRepository.existsById(id)) {
            throw new ResourceNotFoundException(
                    "Employee not found with ID: " + id);
        }

        return employeeRepository.updateSalaryByEmployeeId(id, salary);
    }

    // 24. JPQL Delete Employees by Department

    @CacheEvict(cacheNames = {"employees", "employeeById"}, allEntries = true)
    @Transactional
    public int deleteEmployeesByDepartmentUsingJPQL(String department) {

        if (department == null || department.isBlank()) {
            throw new IllegalArgumentException(
                    "Department cannot be empty");
        }

        return employeeRepository.deleteEmployeesByDepartment(
                department.trim());
    }

    // 25. Sorting

    @Transactional(readOnly = true)
    public List<EmployeeResponseDTO> getAllEmployeesSorted(
            String sortBy, String direction) {

        List<String> allowedFields = List.of(
                "id", "name", "email",
                "department.name", "salary", "joiningDate"
        );

        if (sortBy == null || !allowedFields.contains(sortBy)) {
            throw new IllegalArgumentException(
                    "Invalid sorting field. Allowed fields: " + allowedFields);
        }

        if (direction == null
                || (!direction.equalsIgnoreCase("ASC")
                && !direction.equalsIgnoreCase("DESC"))) {
            throw new IllegalArgumentException(
                    "Direction must be ASC or DESC");
        }

        Sort sort = direction.equalsIgnoreCase("DESC")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        return employeeRepository.findAll(sort)
                .stream()
                .map(EmployeeMapper::toResponse)
                .toList();
    }

    // 26. Pagination

    @Transactional(readOnly = true)
    public Page<EmployeeResponseDTO> getEmployeesWithPagination(
            int page, int size) {

        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page number cannot be negative");
        }

        if (size <= 0 || size > 100) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and 100");
        }

        Pageable pageable = PageRequest.of(page, size);

        return employeeRepository.findAll(pageable)
                .map(EmployeeMapper::toResponse);
    }

    // 27. GROUP BY Department

    @Transactional(readOnly = true)
    public List<DepartmentSalarySummaryDTO> getDepartmentSalarySummary() {

        return employeeRepository.getDepartmentSalarySummary();
    }

    // 28. GROUP BY + HAVING

    @Transactional(readOnly = true)
    public List<DepartmentSalarySummaryDTO> getDepartmentsWithTotalSalaryAbove(
            double minimumTotalSalary) {

        if (!Double.isFinite(minimumTotalSalary)
                || minimumTotalSalary < 0) {
            throw new IllegalArgumentException(
                    "Minimum salary must be non-negative");
        }

        return employeeRepository.getDepartmentsWithTotalSalaryAbove(
                minimumTotalSalary);
    }

    // 29. Native SQL + Projection

    @Transactional(readOnly = true)
    public List<EmployeeSummaryProjection> getEmployeeSummaryByDepartment(
            String department) {

        if (department == null || department.isBlank()) {
            throw new IllegalArgumentException(
                    "Department cannot be empty");
        }

        return employeeRepository.findEmployeeSummaryByDepartmentNative(
                department.trim());
    }

    // 30. Dynamic Search Using JPA Specifications

    @Transactional(readOnly = true)
    public Page<EmployeeResponseDTO> searchEmployees(
            String name,
            String email,
            String department,
            Double minSalary,
            Double maxSalary,
            int page,
            int size,
            String sortBy,
            String direction) {

        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page number cannot be negative");
        }

        if (size <= 0 || size > 100) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and 100");
        }

        if (minSalary != null
                && (!Double.isFinite(minSalary) || minSalary < 0)) {
            throw new IllegalArgumentException(
                    "Minimum salary must be non-negative");
        }

        if (maxSalary != null
                && (!Double.isFinite(maxSalary) || maxSalary < 0)) {
            throw new IllegalArgumentException(
                    "Maximum salary must be non-negative");
        }

        if (minSalary != null && maxSalary != null
                && minSalary > maxSalary) {
            throw new IllegalArgumentException(
                    "Minimum salary cannot exceed maximum salary");
        }

        List<String> allowedFields = List.of(
                "id", "name", "email",
                "department.name", "salary", "joiningDate"
        );

        if (sortBy == null || !allowedFields.contains(sortBy)) {
            throw new IllegalArgumentException(
                    "Invalid sorting field. Allowed fields: " + allowedFields);
        }

        if (direction == null
                || (!direction.equalsIgnoreCase("ASC")
                && !direction.equalsIgnoreCase("DESC"))) {
            throw new IllegalArgumentException(
                    "Direction must be ASC or DESC");
        }

        Specification<Employee> specification =
                (root, query, criteriaBuilder) ->
                        criteriaBuilder.conjunction();

        if (name != null && !name.isBlank()) {
            specification = specification.and(
                    EmployeeSpecification.hasName(name.trim()));
        }

        if (email != null && !email.isBlank()) {
            specification = specification.and(
                    EmployeeSpecification.hasEmail(email.trim()));
        }

        if (department != null && !department.isBlank()) {
            specification = specification.and(
                    EmployeeSpecification.hasDepartment(department.trim()));
        }

        if (minSalary != null) {
            specification = specification.and(
                    EmployeeSpecification.salaryGreaterThan(minSalary));
        }

        if (maxSalary != null) {
            specification = specification.and(
                    EmployeeSpecification.salaryLessThan(maxSalary));
        }

        Sort sort = direction.equalsIgnoreCase("DESC")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        return employeeRepository.findAll(specification, pageable)
                .map(EmployeeMapper::toResponse);
    }

    // 31. Transactional Employee Department Transfer

    @CacheEvict(cacheNames = {"employees", "employeeById"}, allEntries = true)
    @Transactional(rollbackFor = Exception.class)
    public EmployeeResponseDTO transferEmployeeToDepartment(
            Long employeeId,
            String targetDepartmentName) {

        if (employeeId == null || employeeId <= 0) {
            throw new IllegalArgumentException(
                    "Employee ID must be positive");
        }

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Employee not found with ID: " + employeeId));

        Department targetDepartment =
                getDepartmentOrThrow(targetDepartmentName);

        if (employee.getDepartment() != null
                && employee.getDepartment().getId()
                .equals(targetDepartment.getId())) {
            throw new IllegalArgumentException(
                    "Employee already belongs to this department");
        }

        employee.setDepartment(targetDepartment);

        Employee updatedEmployee =
                employeeRepository.save(employee);

        return EmployeeMapper.toResponse(updatedEmployee);
    }
}
