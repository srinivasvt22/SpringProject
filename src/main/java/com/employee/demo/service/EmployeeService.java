package com.employee.demo.service;

import com.employee.demo.entity.Employee;
import com.employee.demo.repository.EmployeeRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Employee Service Class
 * Handles business logic for Employee entity
 */
@Service
@Transactional
@Slf4j
public class EmployeeService {

    @Autowired
    private EmployeeRepository employeeRepository;

    /**
     * Get all employees
     * @return List of all employees
     */
    public List<Employee> getAllEmployees() {
        log.info("Fetching all employees");
        return employeeRepository.findAll();
    }

    /**
     * Get employee by ID
     * @param id Employee ID
     * @return Optional containing employee if found
     */
    public Optional<Employee> getEmployeeById(Long id) {
        log.info("Fetching employee with id: {}", id);
        return employeeRepository.findById(id);
    }

    /**
     * Get employee by number
     * @param number Employee number
     * @return Optional containing employee if found
     */
    public Optional<Employee> getEmployeeByNumber(String number) {
        log.info("Fetching employee with number: {}", number);
        return employeeRepository.findByNumber(number);
    }

    /**
     * Create new employee
     * @param employee Employee object to create
     * @return Created employee
     */
    public Employee createEmployee(Employee employee) {
        log.info("Creating new employee with number: {}", employee.getNumber());
        
        if (employeeRepository.existsByNumber(employee.getNumber())) {
            log.error("Employee with number {} already exists", employee.getNumber());
            throw new IllegalArgumentException("Employee with this number already exists");
        }
        
        employee.setCreatedAt(System.currentTimeMillis());
        employee.setUpdatedAt(System.currentTimeMillis());
        return employeeRepository.save(employee);
    }

    /**
     * Update existing employee
     * @param id Employee ID
     * @param employeeDetails Updated employee details
     * @return Updated employee
     */
    public Employee updateEmployee(Long id, Employee employeeDetails) {
        log.info("Updating employee with id: {}", id);
        
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Employee with id {} not found", id);
                    return new RuntimeException("Employee not found");
                });

        employee.setName(employeeDetails.getName());
        employee.setNumber(employeeDetails.getNumber());
        employee.setAddress(employeeDetails.getAddress());
        employee.setUpdatedAt(System.currentTimeMillis());

        return employeeRepository.save(employee);
    }

    /**
     * Delete employee
     * @param id Employee ID
     */
    public void deleteEmployee(Long id) {
        log.info("Deleting employee with id: {}", id);
        
        if (!employeeRepository.existsById(id)) {
            log.error("Employee with id {} not found", id);
            throw new RuntimeException("Employee not found");
        }
        
        employeeRepository.deleteById(id);
    }

    /**
     * Get total number of employees
     * @return Count of employees
     */
    public long getEmployeeCount() {
        log.info("Counting total employees");
        return employeeRepository.count();
    }
}
