package com.reliaquest.api.controller;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.reliaquest.api.model.CreateEmployeeInput;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.service.EmployeeService;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(EmployeeController.class)
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EmployeeService employeeService;

    @Autowired
    private ObjectMapper objectMapper;

    private Employee testEmployee1;
    private Employee testEmployee2;
    private Employee testEmployee3;

    @BeforeEach
    void setUp() {
        testEmployee1 = Employee.builder()
                .id(UUID.randomUUID())
                .name("John Doe")
                .salary(75000)
                .age(30)
                .title("Software Engineer")
                .email("john.doe@company.com")
                .build();

        testEmployee2 = Employee.builder()
                .id(UUID.randomUUID())
                .name("Jane Smith")
                .salary(85000)
                .age(28)
                .title("Senior Software Engineer")
                .email("jane.smith@company.com")
                .build();

        testEmployee3 = Employee.builder()
                .id(UUID.randomUUID())
                .name("Bob Wilson")
                .salary(95000)
                .age(35)
                .title("Tech Lead")
                .email("bob.wilson@company.com")
                .build();
    }

    @Test
    void getAllEmployees_whenEmployeesExist_returns200WithEmployeeList() throws Exception {
        // Arrange
        List<Employee> employees = Arrays.asList(testEmployee1, testEmployee2, testEmployee3);
        when(employeeService.getAllEmployees()).thenReturn(employees);

        // Act & Assert
        mockMvc.perform(get("/api/v1/employee"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].employee_name").value("John Doe"))
                .andExpect(jsonPath("$[1].employee_name").value("Jane Smith"))
                .andExpect(jsonPath("$[2].employee_name").value("Bob Wilson"));

        verify(employeeService).getAllEmployees();
    }

    @Test
    void getAllEmployees_whenNoEmployees_returns200WithEmptyArray() throws Exception {
        // Arrange
        when(employeeService.getAllEmployees()).thenReturn(List.of());

        // Act & Assert
        mockMvc.perform(get("/api/v1/employee"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(0));

        verify(employeeService).getAllEmployees();
    }

    @Test
    void getAllEmployees_whenServiceThrows_returnsInternalServerError() throws Exception {
        // Arrange
        when(employeeService.getAllEmployees()).thenThrow(new RuntimeException("Service error"));

        // Act & Assert
        mockMvc.perform(get("/api/v1/employee")).andExpect(status().isInternalServerError());

        verify(employeeService).getAllEmployees();
    }

    @Test
    void searchEmployeesByName_whenMatchExists_returns200WithMatchingEmployees() throws Exception {
        // Arrange
        List<Employee> employees = Arrays.asList(testEmployee1);
        when(employeeService.getEmployeesByNameSearch("John")).thenReturn(employees);

        // Act & Assert
        mockMvc.perform(get("/api/v1/employee/search/John"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].employee_name").value("John Doe"));

        verify(employeeService).getEmployeesByNameSearch("John");
    }

    @Test
    void searchEmployeesByName_whenNoMatches_returns200WithEmptyArray() throws Exception {
        // Arrange
        when(employeeService.getEmployeesByNameSearch("NonExistent")).thenReturn(List.of());

        // Act & Assert
        mockMvc.perform(get("/api/v1/employee/search/NonExistent"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(0));

        verify(employeeService).getEmployeesByNameSearch("NonExistent");
    }

    @Test
    void getEmployeeById_whenEmployeeExists_returns200WithEmployee() throws Exception {
        // Arrange
        String employeeId = testEmployee1.getId().toString();
        when(employeeService.getEmployeeById(employeeId)).thenReturn(Optional.of(testEmployee1));

        // Act & Assert
        mockMvc.perform(get("/api/v1/employee/" + employeeId))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.employee_name").value("John Doe"))
                .andExpect(jsonPath("$.employee_salary").value(75000))
                .andExpect(jsonPath("$.employee_age").value(30));

        verify(employeeService).getEmployeeById(employeeId);
    }

    @Test
    void getEmployeeById_whenEmployeeMissing_returnsNotFound() throws Exception {
        // Arrange
        String employeeId = "non-existent-id";
        when(employeeService.getEmployeeById(employeeId)).thenReturn(Optional.empty());

        // Act & Assert
        mockMvc.perform(get("/api/v1/employee/" + employeeId)).andExpect(status().isNotFound());

        verify(employeeService).getEmployeeById(employeeId);
    }

    @Test
    void getEmployeeById_whenServiceThrows_returnsInternalServerError() throws Exception {
        // Arrange
        String employeeId = "test-id";
        when(employeeService.getEmployeeById(employeeId)).thenThrow(new RuntimeException("Service error"));

        // Act & Assert
        mockMvc.perform(get("/api/v1/employee/" + employeeId)).andExpect(status().isInternalServerError());

        verify(employeeService).getEmployeeById(employeeId);
    }

    @Test
    void getHighestSalary_whenValuePresent_returns200WithSalary() throws Exception {
        // Arrange
        when(employeeService.getHighestSalaryOfEmployees()).thenReturn(95000);

        // Act & Assert
        mockMvc.perform(get("/api/v1/employee/highestSalary"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().string("95000"));

        verify(employeeService).getHighestSalaryOfEmployees();
    }

    @Test
    void getHighestSalary_whenNoEmployees_returns200WithZero() throws Exception {
        // Arrange
        when(employeeService.getHighestSalaryOfEmployees()).thenReturn(0);

        // Act & Assert
        mockMvc.perform(get("/api/v1/employee/highestSalary"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().string("0"));

        verify(employeeService).getHighestSalaryOfEmployees();
    }

    @Test
    void getTopTenHighestEarningNames_whenServiceReturnsThree_returns200WithNames() throws Exception {
        // Arrange
        List<String> employeeNames = Arrays.asList("Bob Wilson", "Jane Smith", "John Doe");
        when(employeeService.getTopTenHighestEarningEmployeeNames()).thenReturn(employeeNames);

        // Act & Assert
        mockMvc.perform(get("/api/v1/employee/topTenHighestEarningEmployeeNames"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0]").value("Bob Wilson"))
                .andExpect(jsonPath("$[1]").value("Jane Smith"))
                .andExpect(jsonPath("$[2]").value("John Doe"));

        verify(employeeService).getTopTenHighestEarningEmployeeNames();
    }

    @Test
    void getTopTenHighestEarningNames_whenNone_returns200WithEmptyArray() throws Exception {
        // Arrange
        when(employeeService.getTopTenHighestEarningEmployeeNames()).thenReturn(List.of());

        // Act & Assert
        mockMvc.perform(get("/api/v1/employee/topTenHighestEarningEmployeeNames"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(0));

        verify(employeeService).getTopTenHighestEarningEmployeeNames();
    }

    @Test
    void createEmployee_whenRequestValid_returns201WithCreatedEmployee() throws Exception {
        // Arrange
        CreateEmployeeInput input = CreateEmployeeInput.builder()
                .name("New Employee")
                .salary(80000)
                .age(25)
                .title("Junior Developer")
                .build();

        Employee createdEmployee = Employee.builder()
                .id(UUID.randomUUID())
                .name("New Employee")
                .salary(80000)
                .age(25)
                .title("Junior Developer")
                .email("newemployee@company.com")
                .build();

        when(employeeService.createEmployee(any(CreateEmployeeInput.class))).thenReturn(createdEmployee);

        // Act & Assert
        mockMvc.perform(post("/api/v1/employee")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.employee_name").value("New Employee"))
                .andExpect(jsonPath("$.employee_salary").value(80000))
                .andExpect(jsonPath("$.employee_age").value(25))
                .andExpect(jsonPath("$.employee_title").value("Junior Developer"));

        verify(employeeService).createEmployee(any(CreateEmployeeInput.class));
    }

    @Test
    void createEmployee_whenNameBlank_returns400() throws Exception {
        // Arrange
        CreateEmployeeInput input = CreateEmployeeInput.builder()
                .name("")
                .salary(80000)
                .age(25)
                .title("Junior Developer")
                .build();

        // Act & Assert
        mockMvc.perform(post("/api/v1/employee")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isBadRequest());

        verify(employeeService, never()).createEmployee(any(CreateEmployeeInput.class));
    }

    @Test
    void createEmployee_whenSalaryNegative_returns400() throws Exception {
        // Arrange
        CreateEmployeeInput input = CreateEmployeeInput.builder()
                .name("New Employee")
                .salary(-1000)
                .age(25)
                .title("Junior Developer")
                .build();

        // Act & Assert
        mockMvc.perform(post("/api/v1/employee")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isBadRequest());

        verify(employeeService, never()).createEmployee(any(CreateEmployeeInput.class));
    }

    @Test
    void createEmployee_whenAgeBelowMinimum_returns400() throws Exception {
        // Arrange
        CreateEmployeeInput input = CreateEmployeeInput.builder()
                .name("New Employee")
                .salary(80000)
                .age(15) // Below minimum age of 16
                .title("Junior Developer")
                .build();

        // Act & Assert
        mockMvc.perform(post("/api/v1/employee")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isBadRequest());

        verify(employeeService, never()).createEmployee(any(CreateEmployeeInput.class));
    }

    @Test
    void createEmployee_whenAgeAboveMaximum_returns400() throws Exception {
        // Arrange
        CreateEmployeeInput input = CreateEmployeeInput.builder()
                .name("New Employee")
                .salary(80000)
                .age(76) // Above maximum age of 75
                .title("Junior Developer")
                .build();

        // Act & Assert
        mockMvc.perform(post("/api/v1/employee")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isBadRequest());

        verify(employeeService, never()).createEmployee(any(CreateEmployeeInput.class));
    }

    @Test
    void createEmployee_whenServiceThrows_returns500() throws Exception {
        // Arrange
        CreateEmployeeInput input = CreateEmployeeInput.builder()
                .name("New Employee")
                .salary(80000)
                .age(25)
                .title("Junior Developer")
                .build();

        when(employeeService.createEmployee(any(CreateEmployeeInput.class)))
                .thenThrow(new RuntimeException("Service error"));

        // Act & Assert
        mockMvc.perform(post("/api/v1/employee")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isInternalServerError());

        verify(employeeService).createEmployee(any(CreateEmployeeInput.class));
    }

    @Test
    void deleteEmployeeById_whenEmployeeExists_returns200WithDeletedEmployeeName() throws Exception {
        // Arrange
        String employeeId = testEmployee1.getId().toString();
        when(employeeService.deleteEmployeeById(employeeId)).thenReturn(Optional.of("John Doe"));

        // Act & Assert
        mockMvc.perform(delete("/api/v1/employee/" + employeeId))
                .andExpect(status().isOk())
                .andExpect(content().contentType("text/plain;charset=UTF-8"))
                .andExpect(content().string("John Doe"));

        verify(employeeService).deleteEmployeeById(employeeId);
    }

    @Test
    void deleteEmployeeById_whenEmployeeMissing_returns404() throws Exception {
        // Arrange
        String employeeId = "non-existent-id";
        when(employeeService.deleteEmployeeById(employeeId))
                .thenReturn(Optional.empty());

        // Act & Assert
        mockMvc.perform(delete("/api/v1/employee/" + employeeId)).andExpect(status().isNotFound());;

        verify(employeeService).deleteEmployeeById(employeeId);
    }

    @Test
    void deleteEmployeeById_whenServiceThrows_returns500() throws Exception {
        // Arrange
        String employeeId = "test-id";
        when(employeeService.deleteEmployeeById(employeeId)).thenThrow(new RuntimeException("Service error"));

        // Act & Assert
        mockMvc.perform(delete("/api/v1/employee/" + employeeId)).andExpect(status().isInternalServerError());

        verify(employeeService).deleteEmployeeById(employeeId);
    }
}
