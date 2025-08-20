package com.employeeDto.lib;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Test class for EmployeeDTO
 */
public class EmployeeDTOTest {

    @Test
    public void testEmployeeDTOCreation() {
        EmployeeDTO dto = new EmployeeDTO(1L, "John Doe", "Software Engineer", new BigDecimal("75000"));
        
        assertEquals(1L, dto.getId());
        assertEquals("John Doe", dto.getName());
        assertEquals("Software Engineer", dto.getRole());
        assertEquals(new BigDecimal("75000"), dto.getSalary());
    }

    @Test
    public void testEmployeeDTOSetters() {
        EmployeeDTO dto = new EmployeeDTO();
        
        dto.setId(2L);
        dto.setName("Jane Smith");
        dto.setRole("Product Manager");
        dto.setSalary(new BigDecimal("85000"));
        
        assertEquals(2L, dto.getId());
        assertEquals("Jane Smith", dto.getName());
        assertEquals("Product Manager", dto.getRole());
        assertEquals(new BigDecimal("85000"), dto.getSalary());
    }

    @Test
    public void testEmployeeDTOEquality() {
        EmployeeDTO dto1 = new EmployeeDTO(1L, "John Doe", "Software Engineer", new BigDecimal("75000"));
        EmployeeDTO dto2 = new EmployeeDTO(1L, "John Doe", "Software Engineer", new BigDecimal("75000"));
        EmployeeDTO dto3 = new EmployeeDTO(2L, "Jane Smith", "Product Manager", new BigDecimal("85000"));
        
        assertEquals(dto1, dto2);
        assertNotEquals(dto1, dto3);
        assertEquals(dto1.hashCode(), dto2.hashCode());
    }

    @Test
    public void testEmployeeDTOToString() {
        EmployeeDTO dto = new EmployeeDTO(1L, "John Doe", "Software Engineer", new BigDecimal("75000"));
        String toString = dto.toString();
        
        assertTrue(toString.contains("id=1"));
        assertTrue(toString.contains("name='John Doe'"));
        assertTrue(toString.contains("role='Software Engineer'"));
        assertTrue(toString.contains("salary=75000"));
    }
}
