package com.employee.demo.controller;

import com.employee.demo.entity.Employee;
import com.employee.demo.service.EmployeeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Employee Controller
 * REST endpoints for Employee CRUD operations
 */
@RestController
@RequestMapping("/employees")
@Slf4j
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;

    /**
     * Get all employees
     * @return List of employees
     */
    @GetMapping
    public ResponseEntity<List<Employee>> getAllEmployees() {
        log.info("GET /api/employees - Fetching all employees");
        List<Employee> employees = employeeService.getAllEmployees();
        return ResponseEntity.ok(employees);
    }

    /**
     * Get employee by ID
     * @param id Employee ID
     * @return Employee details
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getEmployeeById(@PathVariable Long id) {
        log.info("GET /api/employees/{} - Fetching employee by id", id);
        return employeeService.getEmployeeById(id)
                .map(employee -> ResponseEntity.ok((Object) employee))
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Employee not found with id: " + id));
    }

    /**
     * Get employee by number
     * @param number Employee number
     * @return Employee details
     */
    @GetMapping("/number/{number}")
    public ResponseEntity<?> getEmployeeByNumber(@PathVariable String number) {
        log.info("GET /api/employees/number/{} - Fetching employee by number", number);
        return employeeService.getEmployeeByNumber(number)
                .map(employee -> ResponseEntity.ok((Object) employee))
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Employee not found with number: " + number));
    }

    /**
     * Create new employee
     * @param employee Employee details
     * @return Created employee
     */
    @PostMapping
    public ResponseEntity<?> createEmployee(@RequestBody Employee employee) {
        log.info("POST /api/employees - Creating new employee");
        try {
            Employee createdEmployee = employeeService.createEmployee(employee);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdEmployee);
        } catch (IllegalArgumentException e) {
            log.error("Error creating employee: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * Update employee
     * @param id Employee ID
     * @param employeeDetails Updated employee details
     * @return Updated employee
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateEmployee(@PathVariable Long id, @RequestBody Employee employeeDetails) {
        log.info("PUT /api/employees/{} - Updating employee", id);
        try {
            Employee updatedEmployee = employeeService.updateEmployee(id, employeeDetails);
            return ResponseEntity.ok(updatedEmployee);
        } catch (RuntimeException e) {
            log.error("Error updating employee: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    /**
     * Delete employee
     * @param id Employee ID
     * @return Success message
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteEmployee(@PathVariable Long id) {
        log.info("DELETE /api/employees/{} - Deleting employee", id);
        try {
            employeeService.deleteEmployee(id);
            return ResponseEntity.ok("Employee deleted successfully");
        } catch (RuntimeException e) {
            log.error("Error deleting employee: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    /**
     * Get total number of employees
     * @return Employee count
     */
    @GetMapping("/count/total")
    public ResponseEntity<Long> getEmployeeCount() {
        log.info("GET /api/employees/count/total - Fetching employee count");
        long count = employeeService.getEmployeeCount();
        return ResponseEntity.ok(count);
    }
}
