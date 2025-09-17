package com.kpi360.repository;

import com.kpi360.model.EmployeeSkill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EmployeeSkillRepository extends JpaRepository<EmployeeSkill, EmployeeSkill.EmployeeSkillId> {

    // Find all skills by employeeId (navigates to Employee entity)
    List<EmployeeSkill> findByEmpskillemployee_EmpId(Long empId);

    // Find by both employeeId and skillId
    List<EmployeeSkill> findByEmpskillemployee_EmpIdAndEmpskillskill_SkillId(Long empId, Long skillId);

    // Find all employees having a particular skillId
    List<EmployeeSkill> findByEmpskillskill_SkillId(Long skillId);
}
