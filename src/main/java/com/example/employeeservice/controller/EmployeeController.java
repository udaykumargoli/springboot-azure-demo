package com.example.employeeservice.controller;

import com.example.employeeservice.model.Employee;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@RestController
@RequestMapping("/api")
public class EmployeeController {
    private final List<Employee> employees = new CopyOnWriteArrayList<>(
        List.of(
            new Employee(1, "John", "IT", 50000),
            new Employee(2, "David", "HR", 45000),
            new Employee(3, "Smith", "Finance", 55000)
        )
    );

    @GetMapping("/health")
    public String health() {
        return "Employee Service is running successfully!";
    }

    @GetMapping("/employees")
    public List<Employee> getEmployees() {
        return employees;
    }

    @GetMapping("/employees/{id}")
    public Employee getEmployee(@PathVariable int id) {
        return employees.stream()
            .filter(employee -> employee.getId() == id)
            .findFirst()
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Employee not found: " + id));
    }

    @PostMapping("/employees")
    @ResponseStatus(HttpStatus.CREATED)
    public Employee addEmployee(@RequestBody Employee employee) {
        boolean exists = employees.stream().anyMatch(e -> e.getId() == employee.getId());
        if (exists) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "Employee ID already exists: " + employee.getId());
        }
        employees.add(employee);
        return employee;
    }
}
