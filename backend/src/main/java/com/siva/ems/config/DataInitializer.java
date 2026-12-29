package com.siva.ems.config;

import com.siva.ems.entity.Department;
import com.siva.ems.entity.Employee;
import com.siva.ems.entity.User;
import com.siva.ems.repository.DepartmentRepository;
import com.siva.ems.repository.EmployeeRepository;
import com.siva.ems.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, DepartmentRepository departmentRepository,
                           EmployeeRepository employeeRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.departmentRepository = departmentRepository;
        this.employeeRepository = employeeRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            userRepository.saveAll(List.of(
                    new User("Siva Prasad (Admin)", "admin@ems.com", passwordEncoder.encode("Admin@123"), "ADMIN"),
                    new User("HR Coordinator", "hr@ems.com", passwordEncoder.encode("User@123"), "USER")
            ));
        }

        if (departmentRepository.count() == 0) {
            Department eng = departmentRepository.save(new Department("Engineering", "ENG", "Hyderabad", "Core platform, Java microservices, and web application engineering"));
            Department prod = departmentRepository.save(new Department("Product Management", "PRD", "Bengaluru", "Product strategy, roadmaps, and customer discovery"));
            Department qa = departmentRepository.save(new Department("Quality Engineering", "QAE", "Pune", "Automated testing, API validation, and release assurance"));
            Department hr = departmentRepository.save(new Department("People Operations", "HR", "Hyderabad", "Talent acquisition, onboarding, and employee success"));
            Department fin = departmentRepository.save(new Department("Finance & Analytics", "FIN", "Bengaluru", "Financial planning, payroll, and business analytics"));

            employeeRepository.saveAll(List.of(
                    new Employee("Aarav", "Sharma", "aarav.sharma@company.com", "+91 9848011221", "Senior Java Developer", new BigDecimal("1450000"), LocalDate.of(2023, 3, 15), "ACTIVE", eng),
                    new Employee("Priya", "Nair", "priya.nair@company.com", "+91 9848011222", "Full Stack Engineer", new BigDecimal("1120000"), LocalDate.of(2024, 6, 10), "ACTIVE", eng),
                    new Employee("Rohan", "Verma", "rohan.verma@company.com", "+91 9848011223", "Backend Spring Boot Engineer", new BigDecimal("980000"), LocalDate.of(2025, 1, 20), "ACTIVE", eng),
                    new Employee("Ananya", "Reddy", "ananya.reddy@company.com", "+91 9848011224", "Frontend React Developer", new BigDecimal("920000"), LocalDate.of(2025, 7, 1), "ACTIVE", eng),
                    new Employee("Karthik", "Menon", "karthik.menon@company.com", "+91 9848011225", "Product Manager", new BigDecimal("1680000"), LocalDate.of(2022, 11, 5), "ACTIVE", prod),
                    new Employee("Sneha", "Patel", "sneha.patel@company.com", "+91 9848011226", "Associate Product Manager", new BigDecimal("1050000"), LocalDate.of(2024, 9, 12), "ON_LEAVE", prod),
                    new Employee("Vikram", "Desai", "vikram.desai@company.com", "+91 9848011227", "QA Automation Lead", new BigDecimal("1240000"), LocalDate.of(2023, 8, 18), "ACTIVE", qa),
                    new Employee("Meera", "Iyer", "meera.iyer@company.com", "+91 9848011228", "API Test Engineer", new BigDecimal("850000"), LocalDate.of(2025, 4, 2), "ACTIVE", qa),
                    new Employee("Divya", "Kulkarni", "divya.kulkarni@company.com", "+91 9848011229", "HR Business Partner", new BigDecimal("940000"), LocalDate.of(2023, 5, 22), "ACTIVE", hr),
                    new Employee("Siddharth", "Joshi", "siddharth.joshi@company.com", "+91 9848011230", "Financial Analyst", new BigDecimal("1020000"), LocalDate.of(2024, 2, 14), "ACTIVE", fin)
            ));
        }
    }
}
