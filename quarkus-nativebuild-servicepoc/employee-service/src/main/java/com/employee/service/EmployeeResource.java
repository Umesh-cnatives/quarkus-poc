package com.employee.service;

import com.employeeDto.lib.EmployeeDTO;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.Map;

/**
 * REST resource for Employee CRUD operations
 */
@Path("/api/employees")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class EmployeeResource {

    @Inject
    EmployeeRepository employeeRepository;

    @GET
    public List<EmployeeDTO> getAllEmployees() {
        return employeeRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @GET
    @Path("/{id}")
    public Response getEmployeeById(@PathParam("id") Long id) {
        Optional<Employee> employee = employeeRepository.findById(id);
        if (employee.isPresent()) {
            return Response.ok(convertToDTO(employee.get())).build();
        } else {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("Employee not found with id: " + id)
                    .build();
        }
    }

    @GET
    @Path("/role/{role}")
    public List<EmployeeDTO> getEmployeesByRole(@PathParam("role") String role) {
        return employeeRepository.findByRole(role).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @POST
    public Response createEmployee(EmployeeDTO employeeDTO) {
        if (employeeDTO.getName() == null || employeeDTO.getName().trim().isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Employee name is required")
                    .build();
        }

        Employee employee = employeeRepository.createEmployee(
                employeeDTO.getName(),
                employeeDTO.getRole(),
                employeeDTO.getSalary() != null ? employeeDTO.getSalary() : BigDecimal.ZERO
        );

        return Response.status(Response.Status.CREATED)
                .entity(convertToDTO(employee))
                .build();
    }

    @PUT
    @Path("/{id}")
    public Response updateEmployee(@PathParam("id") Long id, EmployeeDTO employeeDTO) {
        if (employeeDTO.getName() == null || employeeDTO.getName().trim().isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Employee name is required")
                    .build();
        }

        Optional<Employee> updatedEmployee = employeeRepository.updateEmployee(
                id,
                employeeDTO.getName(),
                employeeDTO.getRole(),
                employeeDTO.getSalary() != null ? employeeDTO.getSalary() : BigDecimal.ZERO
        );

        if (updatedEmployee.isPresent()) {
            return Response.ok(convertToDTO(updatedEmployee.get())).build();
        } else {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("Employee not found with id: " + id)
                    .build();
        }
    }

    @DELETE
    @Path("/{id}")
    public Response deleteEmployee(@PathParam("id") Long id) {
        boolean deleted = employeeRepository.deleteEmployee(id);
        if (deleted) {
            return Response.noContent().build();
        } else {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("Employee not found with id: " + id)
                    .build();
        }
    }

    @GET
    @Path("/count")
    public Response getEmployeeCount() {
        long count = employeeRepository.count();
        return Response.ok(Map.of("count", count)).build();
    }

    private EmployeeDTO convertToDTO(Employee employee) {
        return new EmployeeDTO(
                employee.getId(),
                employee.getName(),
                employee.getRole(),
                employee.getSalary()
        );
    }
}
