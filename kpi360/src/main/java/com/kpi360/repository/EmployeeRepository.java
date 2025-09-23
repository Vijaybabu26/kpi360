package com.kpi360.repository;

import com.kpi360.model.Employee;
import com.kpi360.model.Company;
import com.kpi360.model.Department;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@EnableJpaRepositories
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    Optional<Employee> findByEmpId(Long empId);

    List<Employee> findByEmpcompany(Company empcompany);
    List<Employee> findByEmpcompany_CompanyId(Long companyId);

    List<Employee> findByempdepartment(Department empdepartment);

//    List<Employee> findByEmpName(String empName);
    List<Employee> findByEmpNameContainingIgnoreCase(String keyword);

    List<Employee> findByEmpdesignation(String empdesignation);
    List<Employee> findByEmpdesignationContainingIgnoreCase(String keyword);

    Optional<Employee> findByEmpemail(String empemail);

    Optional<Employee> findByEmpphone(String empphone);

    List<Employee> findByEmpdateJoined(LocalDate empdateJoined);
    List<Employee> findByEmpdateJoinedBetween(LocalDate start, LocalDate end);

    Optional<Employee> findByEmppasswordHash(String emppasswordHash);

    List<Employee> findByEmplastLogin(LocalDateTime emplastLogin);
    List<Employee> findByEmplastLoginBetween(LocalDateTime start, LocalDateTime end);

    List<Employee> findByEmpisOnlineTrue();
    List<Employee> findByEmpisOnlineFalse();

    List<Employee> findByEmpisActiveTrue();
    List<Employee> findByEmpisActiveFalse();

    List<Employee> findByEmpcreatedOn(LocalDateTime empcreatedOn);
    List<Employee> findByEmpcreatedOnBetween(LocalDateTime start, LocalDateTime end);

    List<Employee> findByEmpupdatedOn(LocalDateTime empupdatedOn);
    List<Employee> findByEmpupdatedOnBetween(LocalDateTime start, LocalDateTime end);

    List<Employee> findByEmpType(Employee.EmployeeType empType);

    List<Employee> findByEmplocale(String emplocale);

	List<Employee> findByEmpcompanyAndEmpdepartment(Company company, Department department);

	List<Employee> findByEmpemailContainingIgnoreCase(String searchKeyword);

	List<Employee> findAll(Specification<Employee> spec);

	Optional<Employee> findByEmpName(String currentUsername);

//	Page<Employee> findByFilters(String name, String email, String designation, Long deptId, Long compId,
//			Pageable pageable);
	
	
	
//	Optional<Employee> findByEmpemail(String email);

 
}
