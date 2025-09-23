package com.kpi360.repository;

import com.kpi360.model.EmployeeKpi;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
//public interface EmployeeKpiRepository extends JpaRepository<EmployeeKpi, Long> {
//
//    List<EmployeeKpi> findByEmpkpiemployee_EmpId(@Param("empId") Long empId);
//
//    Page<EmployeeKpi> findByEmpkpiemployee_EmpIdAndEmpkpi_Kpicompany_CompanyId(
//            @Param("empId") Long empId,
//            @Param("companyId") Long companyId,
//            Pageable pageable);
//}
//public interface EmployeeKpiRepository extends JpaRepository<EmployeeKpi, Long> {
//    // Find all KPIs for a specific employee
//    List<EmployeeKpi> findByEmpkpiemployee_EmpId(Long empId);
//    
////    // Find KPIs by employee and period range
//    @Query("SELECT ek FROM EmployeeKpi ek WHERE ek.empkpiemployee.empId = :empId AND ek.empkpiperiodStart >= :startDate AND ek.empkpiperiodEnd <= :endDate")
//    List<EmployeeKpi> findByEmpkpiemployee_EmpIdAndPeriodBetween(
//            @Param("empId") Long empId,
//            @Param("startDate") LocalDate startDate,
//            @Param("endDate") LocalDate endDate);
//    
//    // Find KPIs by status (e.g., IN_PROGRESS, COMPLETED)
//    List<EmployeeKpi> findByEmpkpiemployee_EmpIdAndEmpkpistatus(Long empId, EmployeeKpi.Status status);
//}

public interface EmployeeKpiRepository extends JpaRepository<EmployeeKpi, Long> {

    // Find all KPIs for a specific employee
    List<EmployeeKpi> findByEmpkpiemployee_EmpId(Long empId);

    // Find KPIs by employee and period range
    @Query("SELECT ek FROM EmployeeKpi ek " +
           "WHERE ek.empkpiemployee.empId = :empId " +
           "AND ek.empkpiperiodStart >= :startDate " +
           "AND ek.empkpiperiodEnd <= :endDate")
    List<EmployeeKpi> findByEmpkpiemployee_EmpIdAndEmpkpiperiodRange(
            @Param("empId") Long empId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    // Find KPIs by status
    List<EmployeeKpi> findByEmpkpiemployee_EmpIdAndEmpkpistatus(Long empId, EmployeeKpi.Status status);
    @Query("SELECT ek FROM EmployeeKpi ek WHERE ek.empkpiId = :empKpiId AND ek.empkpiemployee.empId = :empId")
    Optional<EmployeeKpi> findByEmpkpiIdAndEmpkpiemployeeEmpId(@Param("empKpiId") Long empKpiId, @Param("empId") Long empId);
}
