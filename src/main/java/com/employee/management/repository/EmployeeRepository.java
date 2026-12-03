
package com.employee.management.repository;

import com.employee.management.dto.DepartmentSalarySummaryDTO;
import com.employee.management.dto.EmployeeSummaryProjection;
import com.employee.management.model.Employee;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EmployeeRepository
        extends JpaRepository<Employee, Long>,
        JpaSpecificationExecutor<Employee> {

    // Basic derived queries

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    Optional<Employee> findByEmailIgnoreCase(String email);

    List<Employee> findByDepartment_NameIgnoreCase(String department);

    List<Employee> findBySalaryGreaterThan(double salary);

    List<Employee> findBySalaryLessThan(double salary);

    List<Employee> findByNameContainingIgnoreCase(String name);

    List<Employee> findByDepartment_NameIgnoreCaseAndSalaryGreaterThan(
            String department, double salary);

    List<Employee> findByDepartment_NameIgnoreCaseOrderBySalaryDesc(
            String department);

    List<Employee> findBySalaryBetween(double min, double max);

    long countByDepartment_NameIgnoreCase(String department);

    boolean existsByDepartment_NameIgnoreCase(String department);


    // JPQL SELECT queries

    @Query("""
            SELECT e FROM Employee e
            WHERE LOWER(e.department.name) = LOWER(:department)
            """)
    List<Employee> findEmployeesUsingJPQL(
            @Param("department") String department);

    @Query("""
            SELECT e FROM Employee e
            WHERE LOWER(e.department.name) = LOWER(:department)
            AND e.salary > :salary
            """)
    List<Employee> findByDepartmentAndMinimumSalary(
            @Param("department") String department,
            @Param("salary") double salary);

    @Query("""
            SELECT e FROM Employee e
            WHERE LOWER(e.department.name) = LOWER(?1)
            AND e.salary > ?2
            """)
    List<Employee> findByDepartmentAndSalaryPosition(
            String department, double salary);

    @Query("""
            SELECT e FROM Employee e
            WHERE LOWER(e.department.name) = LOWER(:department1)
            OR LOWER(e.department.name) = LOWER(:department2)
            """)
    List<Employee> findByTwoDepartments(
            @Param("department1") String department1,
            @Param("department2") String department2);

    @Query("""
            SELECT e FROM Employee e
            WHERE e.salary BETWEEN :minSalary AND :maxSalary
            """)
    List<Employee> findEmployeesBySalaryRange(
            @Param("minSalary") double minSalary,
            @Param("maxSalary") double maxSalary);

    @Query("""
            SELECT e FROM Employee e
            WHERE LOWER(e.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
            OR LOWER(e.email) LIKE LOWER(CONCAT('%', :keyword, '%'))
            """)
    List<Employee> searchEmployeesByKeyword(
            @Param("keyword") String keyword);

    @Query("""
            SELECT e FROM Employee e
            WHERE LOWER(e.department.name) IN :departments
            """)
    List<Employee> findEmployeesByDepartments(
            @Param("departments") List<String> departments);


    // Aggregate queries

    @Query("SELECT COUNT(e) FROM Employee e")
    Long countAllEmployees();

    @Query("SELECT SUM(e.salary) FROM Employee e")
    Double calculateTotalSalary();

    @Query("SELECT AVG(e.salary) FROM Employee e")
    Double calculateAverageSalary();

    @Query("SELECT MIN(e.salary) FROM Employee e")
    Double findMinimumSalary();

    @Query("SELECT MAX(e.salary) FROM Employee e")
    Double findMaximumSalary();


    // JPQL UPDATE

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            UPDATE Employee e
            SET e.salary = :salary
            WHERE e.id = :id
            """)
    int updateSalaryByEmployeeId(
            @Param("id") Long id,
            @Param("salary") double salary);


    // JPQL DELETE

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            DELETE FROM Employee e
            WHERE e.department.id IN (
                SELECT d.id FROM Department d
                WHERE LOWER(d.name) = LOWER(:department)
            )
            """)
    int deleteEmployeesByDepartment(
            @Param("department") String department);


    // GROUP BY

    @Query("""
            SELECT new com.employee.management.dto.DepartmentSalarySummaryDTO(
                e.department.name,
                COUNT(e),
                SUM(e.salary),
                AVG(e.salary)
            )
            FROM Employee e
            GROUP BY e.department.name
            """)
    List<DepartmentSalarySummaryDTO> getDepartmentSalarySummary();


    // GROUP BY + HAVING

    @Query("""
            SELECT new com.employee.management.dto.DepartmentSalarySummaryDTO(
                e.department.name,
                COUNT(e),
                SUM(e.salary),
                AVG(e.salary)
            )
            FROM Employee e
            GROUP BY e.department.name
            HAVING SUM(e.salary) > :minimumTotalSalary
            """)
    List<DepartmentSalarySummaryDTO> getDepartmentsWithTotalSalaryAbove(
            @Param("minimumTotalSalary") double minimumTotalSalary);


    // Native SQL + interface projection

    @Query(value = """
            SELECT
                e.id AS id,
                e.name AS employeeName,
                e.email AS email,
                d.name AS department,
                e.salary AS salary
            FROM employees e
            JOIN departments d
                ON e.department_id = d.id
            WHERE LOWER(d.name) = LOWER(:department)
            """, nativeQuery = true)
    List<EmployeeSummaryProjection> findEmployeeSummaryByDepartmentNative(
            @Param("department") String department);
    @Query("""
    SELECT e
    FROM Employee e
    JOIN FETCH e.department
    """)
    List<Employee> findAllWithDepartment();
}
