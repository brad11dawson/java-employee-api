package com.reliaquest.api.service;

import com.reliaquest.api.model.CreateEmployeeInput;
import com.reliaquest.api.model.Employee;

import io.micrometer.common.lang.NonNull;

import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

@Service
public class EmployeeService {

    // Response wrapper class to handle the mock server's response format
    public record ApiResponse<T>(T data, String status, String error) {}

    public record DeleteEmployeeRequest(String name) {}

    private static final Logger logger = LoggerFactory.getLogger(EmployeeService.class);

    private final RestTemplate restTemplate;
    private final String mockServerBaseUrl;

    public EmployeeService(
            RestTemplate restTemplate, @Value("${mock.server.url:http://localhost:8112}") String mockServerBaseUrl) {
        this.restTemplate = restTemplate;
        this.mockServerBaseUrl = mockServerBaseUrl;
    }

    public List<Employee> getAllEmployees() {
        logger.info("Fetching all employees from mock server");
        String url = mockServerBaseUrl + "/api/v1/employee";
        logger.info("about to get");

        ResponseEntity<ApiResponse<List<Employee>>> response = restTemplate.exchange(
                url, HttpMethod.GET, null, new ParameterizedTypeReference<ApiResponse<List<Employee>>>() {});

        ApiResponse<List<Employee>> body = response.getBody();

        if (body != null && body.data() != null) {
            logger.info("Successfully fetched employees");
            return body.data();
        }
        logger.warn("Received empty response from mock server");
        return List.of();
    }

    public List<Employee> getEmployeesByNameSearch(@NonNull String searchString) {
        logger.info("Searching employees by name: {}", searchString);
        List<Employee> allEmployees = getAllEmployees();

        return allEmployees.stream()
                .filter(employee -> employee.getName() != null
                        && employee.getName().toLowerCase().contains(searchString.toLowerCase()))
                .toList();
    }

    public Optional<Employee> getEmployeeById(@NonNull String id) {
        logger.info("Fetching employee by ID: {}", id);
        try {
            String url = mockServerBaseUrl + "/api/v1/employee/" + id;
            ResponseEntity<ApiResponse<Employee>> response = restTemplate.exchange(
                    url, HttpMethod.GET, null, new ParameterizedTypeReference<ApiResponse<Employee>>() {});

            ApiResponse<Employee> body = response.getBody();
            if (body != null && body.data() != null) {
                return Optional.of(body.data());
            }
            return Optional.empty();
        } catch (HttpClientErrorException.NotFound e) {
            logger.warn("Employee not found with ID: {}", id);
            return Optional.empty();
        }
    }

    public Integer getHighestSalaryOfEmployees() {
        logger.info("Finding highest salary among all employees");
        List<Employee> employees = getAllEmployees();

        return employees.stream()
                .filter(employee -> employee.getSalary() != null)
                .mapToInt(Employee::getSalary)
                .max()
                .orElse(0);
    }

    public List<String> getTopTenHighestEarningEmployeeNames() {
        logger.info("Finding top 10 highest earning employee names");
        List<Employee> employees = getAllEmployees();

        return employees.stream()
                .filter(employee -> employee.getSalary() != null && employee.getName() != null)
                .sorted((e1, e2) -> Integer.compare(e2.getSalary(), e1.getSalary()))
                .limit(10)
                .map(Employee::getName)
                .toList();
    }

    public Employee createEmployee(@NonNull CreateEmployeeInput input) {
        logger.info("Creating new employee: {}", input.getName());
        String url = mockServerBaseUrl + "/api/v1/employee";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<CreateEmployeeInput> request = new HttpEntity<>(input, headers);

        ResponseEntity<ApiResponse<Employee>> response = restTemplate.exchange(
                url, HttpMethod.POST, request, new ParameterizedTypeReference<ApiResponse<Employee>>() {});
        
        ApiResponse<Employee> body = response.getBody();
        if (body != null && body.data() != null) {
            Employee created = body.data();
            logger.info("Successfully created employee with ID: {}", created.getId());
            return created;
        }
        throw new RuntimeException("Failed to create employee - empty response");
    }

    public Optional<String> deleteEmployeeById(@NonNull String id) {
        logger.info("Deleting employee by ID: {}", id);

        // First, get the employee to retrieve the name
        Optional<Employee> employeeOpt = getEmployeeById(id);
        if (employeeOpt.isEmpty()) {
            return Optional.empty();
        }

        Employee employee = employeeOpt.get();
        String employeeName = employee.getName();

        String url = mockServerBaseUrl + "/api/v1/employee";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        DeleteEmployeeRequest deleteRequest = new DeleteEmployeeRequest(employeeName);
        HttpEntity<DeleteEmployeeRequest> request = new HttpEntity<>(deleteRequest, headers);

        ResponseEntity<ApiResponse<Boolean>> response = restTemplate.exchange(
                url, HttpMethod.DELETE, request, new ParameterizedTypeReference<ApiResponse<Boolean>>() {});

        ApiResponse<Boolean> body = response.getBody();
        if (body != null && body.data() != null && body.data() == true) {
            logger.info("Successfully deleted employee: {}", employeeName);
            return Optional.of(employeeName);
        }

        throw new RuntimeException("Failed to delete employee - operation unsuccessful");
    }
}
