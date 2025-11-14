package com.employee.demo;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Spring Boot Application - Employee Management Demo
 * 
 * Main entry point for the application
 * Features:
 * - CRUD operations for Employee and Library entities
 * - Spring Security with Basic Authentication (In-memory users)
 * - H2 in-memory database
 * - REST API endpoints
 * - SLF4J logging with Logback
 * - JUnit test cases
 * 
 * Default users for testing:
 * - user / password (ROLE_USER)
 * - admin / admin (ROLE_ADMIN)
 */
@SpringBootApplication
@Slf4j
public class EmployeeDemoApplication {

    public static void main(String[] args) {
        log.info("Starting Employee Management Demo Application");
        SpringApplication.run(EmployeeDemoApplication.class, args);
        log.info("Application started successfully on port 8080");
    }
}
