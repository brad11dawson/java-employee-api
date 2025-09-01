package com.reliaquest.api.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.reliaquest.api.model.CreateEmployeeInput;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.service.EmployeeService.ApiResponse;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private RestTemplate restTemplate;

    private EmployeeService employeeService;

    private Employee testEmployee1;
    private Employee testEmployee2;
    private Employee testEmployee3;

    @BeforeEach
    void setUp() {
        employeeService = new EmployeeService(restTemplate, "http://localhost:8112");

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
    void getAllEmployees_whenApiReturnsList_returnsAllEmployees() {
        // Arrange
        List<Employee> expectedEmployees = Arrays.asList(testEmployee1, testEmployee2, testEmployee3);
        ApiResponse<List<Employee>> apiResponse = new ApiResponse<>(expectedEmployees, "success", null);
        ResponseEntity<ApiResponse<List<Employee>>> responseEntity = 
                new ResponseEntity<>(apiResponse, HttpStatus.OK);

        when(restTemplate.exchange(
                        eq("http://localhost:8112/api/v1/employee"),
                        eq(HttpMethod.GET),
                        isNull(),
                        ArgumentMatchers.<ParameterizedTypeReference<ApiResponse<List<Employee>>>>any()))
                .thenReturn(responseEntity);

        // Act
        List<Employee> result = employeeService.getAllEmployees();

        // Assert
        assertEquals(3, result.size());
        assertEquals(expectedEmployees, result);
        verify(restTemplate)
                .exchange(
                        eq("http://localhost:8112/api/v1/employee"),
                        eq(HttpMethod.GET),
                        isNull(),
                        ArgumentMatchers.<ParameterizedTypeReference<List<Employee>>>any());
    }

    @Test
    void getAllEmployees_whenApiReturnsNull_returnsEmptyList() {
        // Arrange
        ApiResponse<List<Employee>> apiResponse = new ApiResponse<>(null, "success", null);
        ResponseEntity<ApiResponse<List<Employee>>> responseEntity =
                new ResponseEntity<>(apiResponse, HttpStatus.OK);

        when(restTemplate.exchange(
                        eq("http://localhost:8112/api/v1/employee"),
                        eq(HttpMethod.GET),
                        isNull(),
                        ArgumentMatchers.<ParameterizedTypeReference<ApiResponse<List<Employee>>>>any()))
                .thenReturn(responseEntity);

        // Act
        List<Employee> result = employeeService.getAllEmployees();

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void getAllEmployees_whenApiThrows_throwsRuntimeException() {
        // Arrange
        String errorMessage = "Connection failed";
        when(restTemplate.exchange(
                        eq("http://localhost:8112/api/v1/employee"),
                        eq(HttpMethod.GET),
                        isNull(),
                        ArgumentMatchers.<ParameterizedTypeReference<ApiResponse<List<Employee>>>>any()))
                .thenThrow(new RuntimeException(errorMessage));

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            employeeService.getAllEmployees();
        });
        assertEquals(errorMessage, exception.getMessage());
    }

    @Test
    void getEmployeesByNameSearch_whenQueryMatches_returnsMatchingEmployees() {
        // Arrange
        List<Employee> allEmployees = Arrays.asList(testEmployee1, testEmployee2, testEmployee3);
        ApiResponse<List<Employee>> apiResponse = new ApiResponse<>(allEmployees, "success", null);
        ResponseEntity<ApiResponse<List<Employee>>> responseEntity =
                new ResponseEntity<>(apiResponse, HttpStatus.OK);

        when(restTemplate.exchange(
                        eq("http://localhost:8112/api/v1/employee"),
                        eq(HttpMethod.GET),
                        isNull(),
                        ArgumentMatchers.<ParameterizedTypeReference<ApiResponse<List<Employee>>>>any()))
                .thenReturn(responseEntity);

        // Act
        List<Employee> result = employeeService.getEmployeesByNameSearch("John");

        // Assert
        assertEquals(1, result.size());
        assertEquals("John Doe", result.get(0).getName());
    }

    @Test
    void getEmployeesByNameSearch_whenCaseDiffers_returnMatch() {
        // Arrange
        List<Employee> allEmployees = Arrays.asList(testEmployee1, testEmployee2, testEmployee3);
        ApiResponse<List<Employee>> apiResponse = new ApiResponse<>(allEmployees, "success", null);
        ResponseEntity<ApiResponse<List<Employee>>> responseEntity =
                new ResponseEntity<>(apiResponse, HttpStatus.OK);

        when(restTemplate.exchange(
                        eq("http://localhost:8112/api/v1/employee"),
                        eq(HttpMethod.GET),
                        isNull(),
                        ArgumentMatchers.<ParameterizedTypeReference<ApiResponse<List<Employee>>>>any()))
                .thenReturn(responseEntity);

        // Act
        List<Employee> result = employeeService.getEmployeesByNameSearch("JANE");

        // Assert
        assertEquals(1, result.size());
        assertEquals("Jane Smith", result.get(0).getName());
    }

    @Test
    void getEmployeeById_whenEmployeeExists_returnsEmployee() {
        // Arrange
        String employeeId = testEmployee1.getId().toString();
        ApiResponse<Employee> apiResponse = new ApiResponse<>(testEmployee1, "success", null);
        ResponseEntity<ApiResponse<Employee>> responseEntity =
                new ResponseEntity<>(apiResponse, HttpStatus.OK);

        when(restTemplate.exchange(
                        eq("http://localhost:8112/api/v1/employee/" + employeeId),
                        eq(HttpMethod.GET),
                        isNull(),
                        ArgumentMatchers.<ParameterizedTypeReference<ApiResponse<Employee>>>any()))
                .thenReturn(responseEntity);

        // Act
        Optional<Employee> result = employeeService.getEmployeeById(employeeId);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(testEmployee1, result.get());
    }

    @Test
    void getEmployeeById_whenEmployeeNotFound_returnsEmptyOptional() {
        // Arrange
        String employeeId = "non-existent-id";
        when(restTemplate.exchange(
                        eq("http://localhost:8112/api/v1/employee/" + employeeId),
                        eq(HttpMethod.GET),
                        isNull(),
                        ArgumentMatchers.<ParameterizedTypeReference<ApiResponse<Employee>>>any()))
                                .thenThrow(HttpClientErrorException.NotFound.create(
                                        HttpStatus.NOT_FOUND,
                                        "Not Found",
                                        null,
                                        null,
                                        null
                                ));

        // Act
        Optional<Employee> result = employeeService.getEmployeeById(employeeId);

        // Assert
        assertFalse(result.isPresent());
    }

    @Test
    void getHighestSalaryOfEmployees_whenEmployeesExist_returnsMaxSalary() {
        // Arrange
        List<Employee> employees = Arrays.asList(testEmployee1, testEmployee2, testEmployee3);
        ApiResponse<List<Employee>> apiResponse = new ApiResponse<>(employees, "success", null);
        ResponseEntity<ApiResponse<List<Employee>>> responseEntity =
                new ResponseEntity<>(apiResponse, HttpStatus.OK);

        when(restTemplate.exchange(
                        eq("http://localhost:8112/api/v1/employee"),
                        eq(HttpMethod.GET),
                        isNull(),
                        ArgumentMatchers.<ParameterizedTypeReference<ApiResponse<List<Employee>>>>any()))
                .thenReturn(responseEntity);

        // Act
        Integer result = employeeService.getHighestSalaryOfEmployees();

        // Assert
        assertEquals(95000, result);
    }

    @Test
    void getHighestSalaryOfEmployees_whenNoEmployees_returnsZero() {
        // Arrange
        ApiResponse<List<Employee>> apiResponse = new ApiResponse<>(List.of(), "success", null);
        ResponseEntity<ApiResponse<List<Employee>>> responseEntity =
                new ResponseEntity<>(apiResponse, HttpStatus.OK);

        when(restTemplate.exchange(
                        eq("http://localhost:8112/api/v1/employee"),
                        eq(HttpMethod.GET),
                        isNull(),
                        ArgumentMatchers.<ParameterizedTypeReference<ApiResponse<List<Employee>>>>any()))
                .thenReturn(responseEntity);

        // Act
        Integer result = employeeService.getHighestSalaryOfEmployees();

        // Assert
        assertEquals(0, result);
    }

    @Test
    void getTopTenHighestEarningEmployeeNames_whenFewerThanTen_returnsNamesSortedBySalaryDesc() {
        // Arrange
        List<Employee> employees = Arrays.asList(testEmployee1, testEmployee2, testEmployee3);
        ApiResponse<List<Employee>> apiResponse = new ApiResponse<>(employees, "success", null);
        ResponseEntity<ApiResponse<List<Employee>>> responseEntity =
                new ResponseEntity<>(apiResponse, HttpStatus.OK);

        when(restTemplate.exchange(
                        eq("http://localhost:8112/api/v1/employee"),
                        eq(HttpMethod.GET),
                        isNull(),
                        ArgumentMatchers.<ParameterizedTypeReference<ApiResponse<List<Employee>>>>any()))
                .thenReturn(responseEntity);

        // Act
        List<String> result = employeeService.getTopTenHighestEarningEmployeeNames();

        // Assert
        assertEquals(3, result.size());
        assertEquals("Bob Wilson", result.get(0)); // Highest salary
        assertEquals("Jane Smith", result.get(1)); // Second highest
        assertEquals("John Doe", result.get(2)); // Third highest
    }

    @Test
    void createEmployee_whenInputIsValid_returnsCreatedEmployee() {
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

        ApiResponse<Employee> apiResponse = new ApiResponse<>(createdEmployee, "success", null);
        ResponseEntity<ApiResponse<Employee>> responseEntity =
                new ResponseEntity<>(apiResponse, HttpStatus.CREATED);

        when(restTemplate.exchange(
                        eq("http://localhost:8112/api/v1/employee"),
                        eq(HttpMethod.POST),
                        any(HttpEntity.class),
                        ArgumentMatchers.<ParameterizedTypeReference<ApiResponse<Employee>>>any()))
                .thenReturn(responseEntity);

        // Act
        Employee result = employeeService.createEmployee(input);

        // Assert
        assertEquals(createdEmployee, result);
        verify(restTemplate)
                .exchange(
                        eq("http://localhost:8112/api/v1/employee"),
                        eq(HttpMethod.POST),
                        any(HttpEntity.class),
                        ArgumentMatchers.<ParameterizedTypeReference<Employee>>any());
    }

    @Test
    void createEmployee_whenApiThrows_throwsException() {
        // Arrange
        String errorMessage = "Error creating employee";
        CreateEmployeeInput input = CreateEmployeeInput.builder()
                .name("New Employee")
                .salary(80000)
                .age(25)
                .title("Junior Developer")
                .build();

        when(restTemplate.exchange(
                        eq("http://localhost:8112/api/v1/employee"),
                        eq(HttpMethod.POST),
                        any(HttpEntity.class),
                        ArgumentMatchers.<ParameterizedTypeReference<ApiResponse<Employee>>>any()))
                .thenThrow(new RuntimeException(errorMessage));

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            employeeService.createEmployee(input);
        });
        assertEquals(errorMessage, exception.getMessage());
    }

    @Test
    void deleteEmployeeById_whenEmployeeExists_returnsDeletedEmployeeName() {
        // Arrange
        String employeeId = testEmployee1.getId().toString();

        // Mock getEmployeeById call
        ApiResponse<Employee> getApiResponse = new ApiResponse<>(testEmployee1, "success", null);
        ResponseEntity<ApiResponse<Employee>> getResponseEntity =
                new ResponseEntity<>(getApiResponse, HttpStatus.OK);

        when(restTemplate.exchange(
                        eq("http://localhost:8112/api/v1/employee/" + employeeId),
                        eq(HttpMethod.GET),
                        isNull(),
                        ArgumentMatchers.<ParameterizedTypeReference<ApiResponse<Employee>>>any()))
                .thenReturn(getResponseEntity);

        // Mock delete call
        ApiResponse<Boolean> deleteApiResponse = new ApiResponse<>(true, "success", null);
        ResponseEntity<ApiResponse<Boolean>> deleteResponseEntity =
                new ResponseEntity<>(deleteApiResponse, HttpStatus.OK);

        when(restTemplate.exchange(
                        eq("http://localhost:8112/api/v1/employee"),
                        eq(HttpMethod.DELETE),
                        any(HttpEntity.class),
                        ArgumentMatchers.<ParameterizedTypeReference<ApiResponse<Boolean>>>any()))
                .thenReturn(deleteResponseEntity);

        // Act
        Optional<String> result = employeeService.deleteEmployeeById(employeeId);

        // Assert
        assertEquals(Optional.of(testEmployee1.getName()), result);
    }

    @Test
    void deleteEmployeeById_whenEmployeeNotFound_returnsEmptyOptional() {
        // Arrange
        String employeeId = "non-existent-id";

        when(restTemplate.exchange(
                        eq("http://localhost:8112/api/v1/employee/" + employeeId),
                        eq(HttpMethod.GET),
                        isNull(),
                        ArgumentMatchers.<ParameterizedTypeReference<ApiResponse<Employee>>>any()))
                .thenThrow(HttpClientErrorException.NotFound.create(
                        HttpStatus.NOT_FOUND,
                        "Not Found",
                        null,
                        null,
                        null
                ));

        // Act
        Optional<Employee> result = employeeService.getEmployeeById(employeeId);

        // Assert
        assertFalse(result.isPresent());
    }
}
