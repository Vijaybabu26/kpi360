package com.kpi360.repository;

import com.kpi360.model.Training;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface TrainingRepository extends JpaRepository<Training, Long> {
//    List<Training> findByTrainingemployeeEmpId(Long empId);
//
////    boolean existsByTrainingcourseNameAndTrainingemployeeEmpId(String courseName, Long empId);
//
//    @Query("SELECT t FROM Training t WHERE " +
//           "t.trainingemployee.empId = :empId AND " +
//           "(:courseName IS NULL OR LOWER(t.trainingcourseName) LIKE LOWER(CONCAT('%', :courseName, '%'))) AND " +
//           "(:provider IS NULL OR LOWER(t.trainingprovider) LIKE LOWER(CONCAT('%', :provider, '%'))) AND " +
//           "(:completionDate IS NULL OR t.trainingcompletionDate = :completionDate)")
//    Page<Training> findByEmployeeAndFilters(
//        @Param("empId") Long empId,
//        @Param("courseName") String courseName,
//        @Param("provider") String provider,
//        @Param("completionDate") LocalDate completionDate,
//        Pageable pageable
//    );
    
 // Find all trainings for a specific employee
    List<Training> findByTrainingemployee_EmpId(Long empId);
    
    // Find trainings by employee and completion date range
    @Query("SELECT t FROM Training t WHERE t.trainingemployee.empId = :empId AND t.trainingcompletionDate BETWEEN :startDate AND :endDate")
    List<Training> findByTrainingemployee_EmpIdAndTrainingcompletionDateBetween(
            @Param("empId") Long empId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);
}