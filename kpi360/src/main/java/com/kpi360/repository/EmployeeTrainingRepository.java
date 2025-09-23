package com.kpi360.repository;

import com.kpi360.model.EmployeeTraining;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EmployeeTrainingRepository extends JpaRepository<EmployeeTraining, Long> {

    // Fetch all trainings by employee ID
    List<EmployeeTraining> findByEmployeeEmpId(Long empId);

    // Fetch all employee trainings by training ID
    List<EmployeeTraining> findByTrainingTrainingId(Long trainingId);

    // Fetch all employee trainings by company ID (through training -> company)
    List<EmployeeTraining> findByTrainingCompanyCompanyId(Long companyId);
}