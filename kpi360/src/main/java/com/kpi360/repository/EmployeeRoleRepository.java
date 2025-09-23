package com.kpi360.repository;

import com.kpi360.model.EmployeeRole;
import com.kpi360.model.Employee;
import com.kpi360.model.Role;
import com.kpi360.model.EmployeeRoleId;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface EmployeeRoleRepository extends JpaRepository<EmployeeRole, EmployeeRoleId> {

    List<EmployeeRole> findByRoleemployee(Employee employee);
    List<EmployeeRole> findByRoleemployee_EmpId(Long empId);

    List<EmployeeRole> findByRole(Role role);
    List<EmployeeRole> findByRole_RoleId(Long roleId);

    Optional<EmployeeRole> findByRoleemployeeAndRole(Employee employee, Role role);
    boolean existsByRoleemployeeAndRole(Employee employee, Role role);

    List<EmployeeRole> findByRoleassignedOn(LocalDateTime assignedOn);
    List<EmployeeRole> findByRoleassignedOnBetween(LocalDateTime start, LocalDateTime end);
//	Optional<EmployeeRole> findByroleemployeeAndrole(Long empId, Long roleId);
 // By full objects
//    Optional<EmployeeRole> findByRoleemployeeAndRole(Employee employee, Role role);
//    boolean existsByRoleemployeeAndRole(Employee employee, Role role);

    // By IDs (using nested property navigation)
    Optional<EmployeeRole> findByRoleemployee_EmpIdAndRole_RoleId(Long empId, Long roleId);

}
