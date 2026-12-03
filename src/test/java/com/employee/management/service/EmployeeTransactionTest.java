
package com.employee.management.service;

import com.employee.management.model.Department;
import com.employee.management.model.Employee;
import com.employee.management.repository.DepartmentRepository;
import com.employee.management.repository.EmployeeRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class EmployeeTransactionTest {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private EmployeeService employeeService;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @Test
    void departmentTransferShouldRollbackWhenTransactionFails() {

        TransactionTemplate transaction =
                new TransactionTemplate(transactionManager);

        String uniqueId = UUID.randomUUID().toString();

        String originalDepartmentName = "Test-Original-" + uniqueId;
        String targetDepartmentName = "Test-Target-" + uniqueId;
        String employeeEmail = "rollback-" + uniqueId + "@example.com";

        List<Long> ids = transaction.execute(status -> {

            Department originalDepartment =
                    departmentRepository.saveAndFlush(
                            new Department(
                                    originalDepartmentName,
                                    "Original test department"
                            )
                    );

            Department targetDepartment =
                    departmentRepository.saveAndFlush(
                            new Department(
                                    targetDepartmentName,
                                    "Target test department"
                            )
                    );

            Employee employee = new Employee(
                    null,
                    "Rollback Test Employee",
                    employeeEmail,
                    originalDepartment,
                    30000.0,
                    LocalDate.now()
            );

            Employee savedEmployee =
                    employeeRepository.saveAndFlush(employee);

            return List.of(
                    savedEmployee.getId(),
                    originalDepartment.getId(),
                    targetDepartment.getId()
            );
        });

        assertNotNull(ids);

        Long employeeId = ids.get(0);
        Long originalDepartmentId = ids.get(1);

        try {

            // Start an outer transaction.
            // The service method joins this transaction.

            assertThrows(
                    IllegalStateException.class,
                    () -> transaction.executeWithoutResult(status -> {

                        employeeService.transferEmployeeToDepartment(
                                employeeId,
                                targetDepartmentName
                        );

                        // Deliberately fail after the transfer.
                        throw new IllegalStateException(
                                "Simulated failure to verify rollback"
                        );
                    })
            );

            // Read the employee in a separate transaction
            // to verify the committed database state.

            Long actualDepartmentId = transaction.execute(status -> {

                Employee employee = employeeRepository.findById(employeeId)
                        .orElseThrow();

                return employee.getDepartment().getId();
            });

            assertEquals(
                    originalDepartmentId,
                    actualDepartmentId,
                    "Department should remain unchanged after rollback"
            );

        } finally {

            // Clean up only the records created by this test.

            transaction.executeWithoutResult(status -> {

                employeeRepository.deleteById(employeeId);

                departmentRepository.deleteById(ids.get(1));
                departmentRepository.deleteById(ids.get(2));
            });
        }
    }
}
