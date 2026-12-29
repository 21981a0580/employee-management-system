package com.siva.ems.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class Dtos {

    public record LoginRequest(
            @NotBlank(message = "Email is required") @Email(message = "Invalid email format") String email,
            @NotBlank(message = "Password is required") String password
    ) {}

    public record RegisterRequest(
            @NotBlank(message = "Full name is required") @Size(min = 2, max = 100) String fullName,
            @NotBlank(message = "Email is required") @Email(message = "Invalid email format") String email,
            @NotBlank(message = "Password is required") @Size(min = 6, max = 64, message = "Password must be at least 6 characters") String password
    ) {}

    public record AuthResponse(
            String token,
            Long userId,
            String fullName,
            String email,
            String role
    ) {}

    public record DepartmentRequest(
            @NotBlank(message = "Department name is required") @Size(max = 80) String name,
            @NotBlank(message = "Department code is required") @Size(max = 20) String code,
            @NotBlank(message = "Location is required") @Size(max = 80) String location,
            @Size(max = 300) String description
    ) {}

    public record DepartmentResponse(
            Long id,
            String name,
            String code,
            String location,
            String description,
            long employeeCount
    ) {}

    public record EmployeeRequest(
            @NotBlank(message = "First name is required") @Size(max = 60) String firstName,
            @NotBlank(message = "Last name is required") @Size(max = 60) String lastName,
            @NotBlank(message = "Email is required") @Email(message = "Invalid email format") @Size(max = 120) String email,
            @Size(max = 25) String phone,
            @NotBlank(message = "Job title is required") @Size(max = 100) String jobTitle,
            @NotNull(message = "Salary is required") @DecimalMin(value = "0.0", inclusive = false, message = "Salary must be positive") BigDecimal salary,
            @NotNull(message = "Hire date is required") LocalDate hireDate,
            @NotBlank(message = "Status is required") String status,
            @NotNull(message = "Department is required") Long departmentId
    ) {}

    public record EmployeeResponse(
            Long id,
            String firstName,
            String lastName,
            String fullName,
            String email,
            String phone,
            String jobTitle,
            BigDecimal salary,
            LocalDate hireDate,
            String status,
            Long departmentId,
            String departmentName,
            String departmentCode
    ) {}

    public record DepartmentStat(String departmentName, String code, long count) {}

    public record DashboardStats(
            long totalEmployees,
            long activeEmployees,
            long totalDepartments,
            BigDecimal averageSalary,
            List<DepartmentStat> departmentBreakdown
    ) {}
}
