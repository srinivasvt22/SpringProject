package com.employee.demo;

import com.employee.demo.controller.EmployeeController;
import com.employee.demo.entity.Employee;
import com.employee.demo.service.EmployeeService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.Arrays;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Employee Controller Test Class
 * Tests REST API endpoints for Employee operations
 */
@SpringBootTest
@AutoConfigureMockMvc
@Slf4j
public class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private EmployeeService employeeService;

    private Employee testEmployee;

    @BeforeEach
    public void setUp() {
        log.info("Setting up test data for EmployeeControllerTest");
        testEmployee = Employee.builder()
                .id(1L)
                .name("John Doe")
                .number("EMP001")
                .address("123 Main Street")
                .build();
    }

    @Test
    @WithMockUser(roles = "USER")
    public void testGetAllEmployees() throws Exception {
        log.info("Test: GET /api/employees");
        when(employeeService.getAllEmployees())
                .thenReturn(Arrays.asList(testEmployee));

        mockMvc.perform(get("/api/employees")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("John Doe"));

        verify(employeeService, times(1)).getAllEmployees();
    }

    @Test
    @WithMockUser(roles = "USER")
    public void testGetEmployeeById() throws Exception {
        log.info("Test: GET /api/employees/1");
        when(employeeService.getEmployeeById(1L))
                .thenReturn(Optional.of(testEmployee));

        mockMvc.perform(get("/api/employees/1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("John Doe"));

        verify(employeeService, times(1)).getEmployeeById(1L);
    }

    @Test
    @WithMockUser(roles = "USER")
    public void testGetEmployeeByIdNotFound() throws Exception {
        log.info("Test: GET /api/employees/999 - Not Found");
        when(employeeService.getEmployeeById(999L))
                .thenReturn(Optional.empty());

        mockMvc.perform(get("/api/employees/999")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "USER")
    public void testGetEmployeeByNumber() throws Exception {
        log.info("Test: GET /api/employees/number/EMP001");
        when(employeeService.getEmployeeByNumber("EMP001"))
                .thenReturn(Optional.of(testEmployee));

        mockMvc.perform(get("/api/employees/number/EMP001")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.number").value("EMP001"));

        verify(employeeService, times(1)).getEmployeeByNumber("EMP001");
    }

    @Test
    @WithMockUser(roles = "USER")
    public void testCreateEmployee() throws Exception {
        log.info("Test: POST /api/employees");
        when(employeeService.createEmployee(any(Employee.class)))
                .thenReturn(testEmployee);

        mockMvc.perform(post("/api/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testEmployee)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("John Doe"));

        verify(employeeService, times(1)).createEmployee(any(Employee.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    public void testUpdateEmployee() throws Exception {
        log.info("Test: PUT /api/employees/1");
        when(employeeService.updateEmployee(eq(1L), any(Employee.class)))
                .thenReturn(testEmployee);

        mockMvc.perform(put("/api/employees/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testEmployee)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("John Doe"));

        verify(employeeService, times(1)).updateEmployee(eq(1L), any(Employee.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    public void testDeleteEmployee() throws Exception {
        log.info("Test: DELETE /api/employees/1");
        doNothing().when(employeeService).deleteEmployee(1L);

        mockMvc.perform(delete("/api/employees/1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        verify(employeeService, times(1)).deleteEmployee(1L);
    }

    @Test
    @WithMockUser(roles = "USER")
    public void testGetEmployeeCount() throws Exception {
        log.info("Test: GET /api/employees/count/total");
        when(employeeService.getEmployeeCount()).thenReturn(1L);

        mockMvc.perform(get("/api/employees/count/total")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value(1));

        verify(employeeService, times(1)).getEmployeeCount();
    }

    @Test
    public void testUnauthorizedAccess() throws Exception {
        log.info("Test: Unauthorized Access");
        mockMvc.perform(get("/api/employees")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized());
    }
}
