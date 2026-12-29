package com.siva.ems.repository;

import com.siva.ems.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);
    long countByDepartmentId(Long departmentId);
    long countByStatusIgnoreCase(String status);

    @Query("""
        SELECT e FROM Employee e
        WHERE (:departmentId IS NULL OR e.department.id = :departmentId)
          AND (:status IS NULL OR UPPER(e.status) = UPPER(:status))
          AND (:search IS NULL OR LOWER(e.firstName) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(e.lastName) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(e.email) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(e.jobTitle) LIKE LOWER(CONCAT('%', :search, '%')))
        ORDER BY e.id DESC
    """)
    List<Employee> searchEmployees(
            @Param("departmentId") Long departmentId,
            @Param("status") String status,
            @Param("search") String search
    );
}
