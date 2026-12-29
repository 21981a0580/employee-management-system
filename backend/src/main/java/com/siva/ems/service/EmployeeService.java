package com.siva.ems.service;

import com.siva.ems.dto.Dtos.*;
import com.siva.ems.entity.Department;
import com.siva.ems.entity.Employee;
import com.siva.ems.exception.DuplicateResourceException;
import com.siva.ems.exception.ResourceNotFoundException;
import com.siva.ems.repository.DepartmentRepository;
import com.siva.ems.repository.EmployeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;

    public EmployeeService(EmployeeRepository employeeRepository, DepartmentRepository departmentRepository) {
        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
    }

    public List<EmployeeResponse> findAll(Long departmentId, String status, String search) {
        String normalizedSearch = (search != null && !search.isBlank()) ? search.trim() : null;
        String normalizedStatus = (status != null && !status.isBlank() && !status.equalsIgnoreCase("ALL")) ? status.trim() : null;
        return employeeRepository.searchEmployees(departmentId, normalizedStatus, normalizedSearch)
                .stream().map(this::toResponse).toList();
    }

    public EmployeeResponse findById(Long id) {
        Employee emp = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));
        return toResponse(emp);
    }

    @Transactional
    public EmployeeResponse create(EmployeeRequest req) {
        if (employeeRepository.existsByEmailIgnoreCase(req.email().trim())) {
            throw new DuplicateResourceException("Employee with email already exists: " + req.email());
        }
        Department dept = departmentRepository.findById(req.departmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with id: " + req.departmentId()));

        Employee emp = new Employee(
                req.firstName().trim(),
                req.lastName().trim(),
                req.email().trim().toLowerCase(),
                req.phone() != null ? req.phone().trim() : "",
                req.jobTitle().trim(),
                req.salary(),
                req.hireDate(),
                req.status().trim().toUpperCase(),
                dept
        );
        return toResponse(employeeRepository.save(emp));
    }

    @Transactional
    public EmployeeResponse update(Long id, EmployeeRequest req) {
        Employee emp = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));
        if (employeeRepository.existsByEmailIgnoreCaseAndIdNot(req.email().trim(), id)) {
            throw new DuplicateResourceException("Another employee already uses email: " + req.email());
        }
        Department dept = departmentRepository.findById(req.departmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with id: " + req.departmentId()));

        emp.setFirstName(req.firstName().trim());
        emp.setLastName(req.lastName().trim());
        emp.setEmail(req.email().trim().toLowerCase());
        emp.setPhone(req.phone() != null ? req.phone().trim() : "");
        emp.setJobTitle(req.jobTitle().trim());
        emp.setSalary(req.salary());
        emp.setHireDate(req.hireDate());
        emp.setStatus(req.status().trim().toUpperCase());
        emp.setDepartment(dept);

        return toResponse(employeeRepository.save(emp));
    }

    @Transactional
    public void delete(Long id) {
        if (!employeeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Employee not found with id: " + id);
        }
        employeeRepository.deleteById(id);
    }

    public DashboardStats getDashboardStats() {
        List<Employee> allEmployees = employeeRepository.findAll();
        long total = allEmployees.size();
        long active = employeeRepository.countByStatusIgnoreCase("ACTIVE");
        List<Department> departments = departmentRepository.findAll();

        BigDecimal avgSalary = BigDecimal.ZERO;
        if (total > 0) {
            BigDecimal sum = allEmployees.stream()
                    .map(Employee::getSalary)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            avgSalary = sum.divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP);
        }

        List<DepartmentStat> breakdown = departments.stream()
                .map(d -> new DepartmentStat(d.getName(), d.getCode(), employeeRepository.countByDepartmentId(d.getId())))
                .toList();

        return new DashboardStats(total, active, departments.size(), avgSalary, breakdown);
    }

    private EmployeeResponse toResponse(Employee e) {
        return new EmployeeResponse(
                e.getId(),
                e.getFirstName(),
                e.getLastName(),
                e.getFirstName() + " " + e.getLastName(),
                e.getEmail(),
                e.getPhone(),
                e.getJobTitle(),
                e.getSalary(),
                e.getHireDate(),
                e.getStatus(),
                e.getDepartment().getId(),
                e.getDepartment().getName(),
                e.getDepartment().getCode()
        );
    }
}
