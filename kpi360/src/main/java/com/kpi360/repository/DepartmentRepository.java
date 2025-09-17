package com.kpi360.repository;

import com.kpi360.model.Department;
import com.kpi360.model.Company;
import com.kpi360.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@EnableJpaRepositories
public interface DepartmentRepository extends JpaRepository<Department, Long> {

    Optional<Department> findByDeptId(Long deptId);

    List<Department> findByDeptcompany(Company deptcompany);
    List<Department> findByDeptcompany_CompanyId(Long companyId);

    Optional<Department> findByDeptNameAndDeptcompany(String deptName, Company deptcompany);
    List<Department> findByDeptNameContainingIgnoreCase(String keyword);

    Optional<Department> findByDeptHead(Employee deptHead);
    List<Department> findByDeptHead_EmpId(Long empId);

    List<Department> findByDeptdescription(String deptdescription);
    List<Department> findByDeptdescriptionContainingIgnoreCase(String keyword);

    List<Department> findByDeptcreatedOn(LocalDateTime deptcreatedOn);
    List<Department> findByDeptcreatedOnBetween(LocalDateTime start, LocalDateTime end);

    List<Department> findByDeptupdatedOn(LocalDateTime deptupdatedOn);
    List<Department> findByDeptupdatedOnBetween(LocalDateTime start, LocalDateTime end);
}
