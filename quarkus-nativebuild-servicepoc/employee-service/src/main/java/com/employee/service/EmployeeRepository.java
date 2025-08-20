package com.employee.service;

import jakarta.enterprise.context.ApplicationScoped;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * In-memory repository for Employee entities
 */
@ApplicationScoped
public class EmployeeRepository {
    
    private final Map<Long, Employee> employees = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);
    
    public EmployeeRepository() {
        // Initialize with some sample data
        initializeSampleData();
    }
    
    private void initializeSampleData() {
        createEmployee("John Doe", "Software Engineer", new BigDecimal("75000"));
        createEmployee("Jane Smith", "Product Manager", new BigDecimal("85000"));
        createEmployee("Bob Johnson", "DevOps Engineer", new BigDecimal("80000"));
    }
    
    public List<Employee> findAll() {
        return new ArrayList<>(employees.values());
    }
    
    public Optional<Employee> findById(Long id) {
        return Optional.ofNullable(employees.get(id));
    }
    
    public Employee createEmployee(String name, String role, BigDecimal salary) {
        Long id = idGenerator.getAndIncrement();
        Employee employee = new Employee(id, name, role, salary);
        employees.put(id, employee);
        return employee;
    }
    
    public Optional<Employee> updateEmployee(Long id, String name, String role, BigDecimal salary) {
        if (employees.containsKey(id)) {
            Employee employee = new Employee(id, name, role, salary);
            employees.put(id, employee);
            return Optional.of(employee);
        }
        return Optional.empty();
    }
    
    public boolean deleteEmployee(Long id) {
        return employees.remove(id) != null;
    }
    
    public List<Employee> findByRole(String role) {
        return employees.values().stream()
                .filter(emp -> role.equals(emp.getRole()))
                .toList();
    }
    
    public long count() {
        return employees.size();
    }
}
