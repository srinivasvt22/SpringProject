package com.employee.demo;

import com.employee.demo.entity.Employee;
import com.employee.demo.repository.EmployeeRepository;
import com.employee.demo.service.EmployeeService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Employee Repository Test Class
 * Tests CRUD operations at repository level
 */
@DataJpaTest
@Slf4j
public class EmployeeRepositoryTest {

    @Autowired
    private EmployeeRepository employeeRepository;

    private Employee testEmployee;

    @BeforeEach
    public void setUp() {
        log.info("Setting up test data for EmployeeRepositoryTest");
        testEmployee = Employee.builder()
                .name("John Doe")
                .number("EMP001")
                .address("123 Main Street")
                .build();
    }

    @Test
    public void testSaveEmployee() {
        log.info("Test: Save Employee");
        Employee saved = employeeRepository.save(testEmployee);
        
        assertNotNull(saved.getId());
        assertEquals("John Doe", saved.getName());
        assertEquals("EMP001", saved.getNumber());
        assertEquals("123 Main Street", saved.getAddress());
    }

    @Test
    public void testFindEmployeeById() {
        log.info("Test: Find Employee by ID");
        Employee saved = employeeRepository.save(testEmployee);
        
        Optional<Employee> found = employeeRepository.findById(saved.getId());
        
        assertTrue(found.isPresent());
        assertEquals("John Doe", found.get().getName());
    }

    @Test
    public void testFindEmployeeByNumber() {
        log.info("Test: Find Employee by Number");
        employeeRepository.save(testEmployee);
        
        Optional<Employee> found = employeeRepository.findByNumber("EMP001");
        
        assertTrue(found.isPresent());
        assertEquals("John Doe", found.get().getName());
    }

    @Test
    public void testUpdateEmployee() {
        log.info("Test: Update Employee");
        Employee saved = employeeRepository.save(testEmployee);
        saved.setName("Jane Doe");
        saved.setAddress("456 Oak Street");
        
        Employee updated = employeeRepository.save(saved);
        
        assertEquals("Jane Doe", updated.getName());
        assertEquals("456 Oak Street", updated.getAddress());
    }

    @Test
    public void testDeleteEmployee() {
        log.info("Test: Delete Employee");
        Employee saved = employeeRepository.save(testEmployee);
        Long id = saved.getId();
        
        employeeRepository.deleteById(id);
        
        Optional<Employee> found = employeeRepository.findById(id);
        assertFalse(found.isPresent());
    }

    @Test
    public void testExistsByNumber() {
        log.info("Test: Check Employee Exists by Number");
        employeeRepository.save(testEmployee);
        
        assertTrue(employeeRepository.existsByNumber("EMP001"));
        assertFalse(employeeRepository.existsByNumber("EMP999"));
    }

    @Test
    public void testFindAll() {
        log.info("Test: Find All Employees");
        employeeRepository.save(testEmployee);
        Employee employee2 = Employee.builder()
                .name("Jane Smith")
                .number("EMP002")
                .address("789 Pine Street")
                .build();
        employeeRepository.save(employee2);
        
        var all = employeeRepository.findAll();
        
        assertEquals(2, all.size());
    }
}
