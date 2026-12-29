package com.siva.ems.service;

import com.siva.ems.dto.Dtos.*;
import com.siva.ems.entity.Department;
import com.siva.ems.exception.DuplicateResourceException;
import com.siva.ems.exception.ResourceNotFoundException;
import com.siva.ems.repository.DepartmentRepository;
import com.siva.ems.repository.EmployeeRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;

    public DepartmentService(DepartmentRepository departmentRepository, EmployeeRepository employeeRepository) {
        this.departmentRepository = departmentRepository;
        this.employeeRepository = employeeRepository;
    }

    public List<DepartmentResponse> findAll() {
        return departmentRepository.findAll(Sort.by("name").ascending()).stream()
                .map(this::toResponse)
                .toList();
    }

    public DepartmentResponse findById(Long id) {
        Department dept = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with id: " + id));
        return toResponse(dept);
    }

    @Transactional
    public DepartmentResponse create(DepartmentRequest req) {
        if (departmentRepository.existsByNameIgnoreCase(req.name().trim())) {
            throw new DuplicateResourceException("Department name already exists: " + req.name());
        }
        if (departmentRepository.existsByCodeIgnoreCase(req.code().trim())) {
            throw new DuplicateResourceException("Department code already exists: " + req.code());
        }
        Department dept = new Department(
                req.name().trim(),
                req.code().trim().toUpperCase(),
                req.location().trim(),
                req.description() != null ? req.description().trim() : ""
        );
        return toResponse(departmentRepository.save(dept));
    }

    @Transactional
    public DepartmentResponse update(Long id, DepartmentRequest req) {
        Department dept = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with id: " + id));
        if (departmentRepository.existsByNameIgnoreCaseAndIdNot(req.name().trim(), id)) {
            throw new DuplicateResourceException("Department name already exists: " + req.name());
        }
        if (departmentRepository.existsByCodeIgnoreCaseAndIdNot(req.code().trim(), id)) {
            throw new DuplicateResourceException("Department code already exists: " + req.code());
        }
        dept.setName(req.name().trim());
        dept.setCode(req.code().trim().toUpperCase());
        dept.setLocation(req.location().trim());
        dept.setDescription(req.description() != null ? req.description().trim() : "");
        return toResponse(departmentRepository.save(dept));
    }

    @Transactional
    public void delete(Long id) {
        if (!departmentRepository.existsById(id)) {
            throw new ResourceNotFoundException("Department not found with id: " + id);
        }
        long count = employeeRepository.countByDepartmentId(id);
        if (count > 0) {
            throw new IllegalStateException("Cannot delete department with " + count + " assigned employee(s). Reassign them first.");
        }
        departmentRepository.deleteById(id);
    }

    private DepartmentResponse toResponse(Department dept) {
        long empCount = employeeRepository.countByDepartmentId(dept.getId());
        return new DepartmentResponse(
                dept.getId(),
                dept.getName(),
                dept.getCode(),
                dept.getLocation(),
                dept.getDescription(),
                empCount
        );
    }
}
