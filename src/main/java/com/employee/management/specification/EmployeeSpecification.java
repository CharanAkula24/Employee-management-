
package com.employee.management.specification;

import com.employee.management.model.Employee;
import org.springframework.data.jpa.domain.Specification;

public class EmployeeSpecification {

    // Search employees by name
    public static Specification<Employee> hasName(String name) {
        return (root, query, cb) ->
                cb.like(
                        cb.lower(root.get("name")),
                        "%" + name.toLowerCase() + "%"
                );
    }

    // Search employees by email
    public static Specification<Employee> hasEmail(String email) {
        return (root, query, cb) ->
                cb.like(
                        cb.lower(root.get("email")),
                        "%" + email.toLowerCase() + "%"
                );
    }

    // Search employees by department name
    public static Specification<Employee> hasDepartment(String department) {
        return (root, query, cb) ->
                cb.equal(
                        cb.lower(root.get("department").get("name")),
                        department.toLowerCase()
                );
    }

    // Salary greater than or equal to minimum salary
    public static Specification<Employee> salaryGreaterThan(
            Double salary) {

        return (root, query, cb) ->
                cb.greaterThanOrEqualTo(
                        root.get("salary"),
                        salary
                );
    }

    // Salary less than or equal to maximum salary
    public static Specification<Employee> salaryLessThan(
            Double salary) {

        return (root, query, cb) ->
                cb.lessThanOrEqualTo(
                        root.get("salary"),
                        salary
                );
    }
}
