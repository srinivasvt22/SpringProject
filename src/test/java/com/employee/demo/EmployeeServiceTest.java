package com.employee.demo;

import com.employee.demo.entity.Employee;
import com.employee.demo.repository.EmployeeRepository;
import com.employee.demo.service.EmployeeService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Employee Service Test Class
 * Tests business logic for Employee operations
 */
@SpringJUnitConfig
@DataJpaTest
@Slf4j
public class EmployeeServiceTest {

    @Autowired
    private EmployeeRepository employeeRepository;

    private EmployeeService employeeService;
    private Employee testEmployee;

    @BeforeEach
    public void setUp() {
        log.info("Setting up test data for EmployeeServiceTest");
        employeeService = new EmployeeService();
        
        // Inject repository using reflection for testing
        try {
            java.lang.reflect.Field field = EmployeeService.class.getDeclaredField("employeeRepository");
            field.setAccessible(true);
            field.set(employeeService, employeeRepository);
        } catch (Exception e) {
            log.error("Failed to inject repository", e);
        }

        testEmployee = Employee.builder()
                .name("John Doe")
                .number("EMP001")
                .address("123 Main Street")
                .build();
    }

    @Test
    public void testCreateEmployee() {
        log.info("Test: Create Employee");
        Employee created = employeeService.createEmployee(testEmployee);
        
        assertNotNull(created.getId());
        assertEquals("John Doe", created.getName());
    }

    @Test
    public void testCreateEmployeeDuplicateNumber() {
        log.info("Test: Create Employee with Duplicate Number");
        employeeService.createEmployee(testEmployee);
        
        Employee duplicate = Employee.builder()
                .name("Jane Doe")
                .number("EMP001")
                .address("456 Oak Street")
                .build();
        
        assertThrows(IllegalArgumentException.class, () -> {
            employeeService.createEmployee(duplicate);
        });
    }

    @Test
    public void testGetAllEmployees() {
        log.info("Test: Get All Employees");
        employeeService.createEmployee(testEmployee);
        Employee employee2 = Employee.builder()
                .name("Jane Smith")
                .number("EMP002")
                .address("789 Pine Street")
                .build();
        employeeService.createEmployee(employee2);
        
        List<Employee> employees = employeeService.getAllEmployees();
        
        assertEquals(2, employees.size());
    }

    @Test
    public void testGetEmployeeById() {
        log.info("Test: Get Employee by ID");
        Employee created = employeeService.createEmployee(testEmployee);
        
        Optional<Employee> found = employeeService.getEmployeeById(created.getId());
        
        assertTrue(found.isPresent());
        assertEquals("John Doe", found.get().getName());
    }

    @Test
    public void testGetEmployeeByNumber() {
        log.info("Test: Get Employee by Number");
        employeeService.createEmployee(testEmployee);
        
        Optional<Employee> found = employeeService.getEmployeeByNumber("EMP001");
        
        assertTrue(found.isPresent());
        assertEquals("John Doe", found.get().getName());
    }

    @Test
    public void testUpdateEmployee() {
        log.info("Test: Update Employee");
        Employee created = employeeService.createEmployee(testEmployee);
        
        Employee updates = Employee.builder()
                .name("Jane Doe")
                .number("EMP001")
                .address("456 Oak Street")
                .build();
        
        Employee updated = employeeService.updateEmployee(created.getId(), updates);
        
        assertEquals("Jane Doe", updated.getName());
        assertEquals("456 Oak Street", updated.getAddress());
    }

    @Test
    public void testUpdateNonExistentEmployee() {
        log.info("Test: Update Non-existent Employee");
        
        assertThrows(RuntimeException.class, () -> {
            employeeService.updateEmployee(999L, testEmployee);
        });
    }

    @Test
    public void testDeleteEmployee() {
        log.info("Test: Delete Employee");
        Employee created = employeeService.createEmployee(testEmployee);
        Long id = created.getId();
        
        employeeService.deleteEmployee(id);
        
        Optional<Employee> found = employeeService.getEmployeeById(id);
        assertFalse(found.isPresent());
    }

    @Test
    public void testDeleteNonExistentEmployee() {
        log.info("Test: Delete Non-existent Employee");
        
        assertThrows(RuntimeException.class, () -> {
            employeeService.deleteEmployee(999L);
        });
    }

    @Test
    public void testGetEmployeeCount() {
        log.info("Test: Get Employee Count");
        employeeService.createEmployee(testEmployee);
        Employee employee2 = Employee.builder()
                .name("Jane Smith")
                .number("EMP002")
                .address("789 Pine Street")
                .build();
        employeeService.createEmployee(employee2);
        
        long count = employeeService.getEmployeeCount();
        
        assertEquals(2, count);
    }
}
