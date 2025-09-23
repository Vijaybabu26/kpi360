package com.kpi360.repository;

import com.kpi360.model.Training;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TrainingRepository extends JpaRepository<Training, Long> {

    // Fetch all trainings by company ID
    List<Training> findByCompanyCompanyId(Long companyId);
}