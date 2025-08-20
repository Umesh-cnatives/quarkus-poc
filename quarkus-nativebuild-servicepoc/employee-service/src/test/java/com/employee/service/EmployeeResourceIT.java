package com.employee.service;

import com.employeeDto.lib.EmployeeDTO;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.*;

/**
 * Integration test for EmployeeResource
 */
@QuarkusTest
public class EmployeeResourceIT {

    @Test
    public void testGetAllEmployees() {
        given()
            .when().get("/api/employees")
            .then()
            .statusCode(200)
            .body("size()", is(3)) // Should have 3 sample employees
            .body("[0].name", is("John Doe"))
            .body("[1].name", is("Jane Smith"))
            .body("[2].name", is("Bob Johnson"));
    }

    @Test
    public void testGetEmployeeById() {
        given()
            .when().get("/api/employees/1")
            .then()
            .statusCode(200)
            .body("id", is(1))
            .body("name", is("John Doe"))
            .body("role", is("Software Engineer"));
    }

    @Test
    public void testGetEmployeeByRole() {
        given()
            .when().get("/api/employees/role/Software Engineer")
            .then()
            .statusCode(200)
            .body("size()", is(1))
            .body("[0].role", is("Software Engineer"));
    }

    @Test
    public void testCreateEmployee() {
        EmployeeDTO newEmployee = new EmployeeDTO();
        newEmployee.setName("Alice Johnson");
        newEmployee.setRole("QA Engineer");
        newEmployee.setSalary(new BigDecimal("70000"));

        given()
            .contentType(ContentType.JSON)
            .body(newEmployee)
            .when().post("/api/employees")
            .then()
            .statusCode(201)
            .body("name", is("Alice Johnson"))
            .body("role", is("QA Engineer"))
            .body("salary", is(70000));
    }

    @Test
    public void testUpdateEmployee() {
        EmployeeDTO updateEmployee = new EmployeeDTO();
        updateEmployee.setName("John Doe Updated");
        updateEmployee.setRole("Senior Software Engineer");
        updateEmployee.setSalary(new BigDecimal("80000"));

        given()
            .contentType(ContentType.JSON)
            .body(updateEmployee)
            .when().put("/api/employees/1")
            .then()
            .statusCode(200)
            .body("name", is("John Doe Updated"))
            .body("role", is("Senior Software Engineer"))
            .body("salary", is(80000));
    }

    @Test
    public void testDeleteEmployee() {
        // First create an employee to delete
        EmployeeDTO newEmployee = new EmployeeDTO();
        newEmployee.setName("Temp Employee");
        newEmployee.setRole("Intern");
        newEmployee.setSalary(new BigDecimal("30000"));

        String location = given()
            .contentType(ContentType.JSON)
            .body(newEmployee)
            .when().post("/api/employees")
            .then()
            .statusCode(201)
            .extract().header("Location");

        // Extract ID from location header
        String id = location.substring(location.lastIndexOf("/") + 1);

        // Now delete the employee
        given()
            .when().delete("/api/employees/" + id)
            .then()
            .statusCode(204);

        // Verify employee is deleted
        given()
            .when().get("/api/employees/" + id)
            .then()
            .statusCode(404);
    }

    @Test
    public void testGetEmployeeCount() {
        given()
            .when().get("/api/employees/count")
            .then()
            .statusCode(200)
            .body("count", is(3)); // Should have 3 sample employees
    }

    @Test
    public void testCreateEmployeeValidation() {
        EmployeeDTO invalidEmployee = new EmployeeDTO();
        // Missing name - should fail validation
        invalidEmployee.setRole("Engineer");
        invalidEmployee.setSalary(new BigDecimal("50000"));

        given()
            .contentType(ContentType.JSON)
            .body(invalidEmployee)
            .when().post("/api/employees")
            .then()
            .statusCode(400)
            .body(containsString("Employee name is required"));
    }
}
