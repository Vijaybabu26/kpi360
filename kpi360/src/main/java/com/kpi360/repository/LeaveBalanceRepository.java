package com.kpi360.repository;

import com.kpi360.model.Employee;
import com.kpi360.model.LeaveBalance;
import com.kpi360.model.LeaveType;
import com.kpi360.model.LeaveRequest;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface LeaveBalanceRepository extends JpaRepository<LeaveBalance, Long> {

    List<LeaveBalance> findByLeaveemployee(Employee employee);

//    Optional<LeaveBalance> findByLeaveemployeeAndLeaveType(Employee employee, LeaveType leaveType);
    Optional<LeaveBalance> findByLeaveemployee_empIdAndLeaveType(Long empId, LeaveType leaveType);

    List<LeaveBalance> findByLeaveyear(Integer leaveyear);

    List<LeaveBalance> findByLeaveType(LeaveType leaveType);

    List<LeaveBalance> findByLeavebalanceGreaterThan(Double balance);

    List<LeaveBalance> findByLeavelastUpdatedAfter(LocalDateTime dateTime);

    @Query("SELECT SUM(lb.leaveused) FROM LeaveBalance lb WHERE lb.leaveemployee = :employee AND lb.leaveyear = :year")
    Double totalLeaveUsedByEmployeeInYear(@Param("employee") Employee employee, @Param("year") Integer year);

    @Query("SELECT SUM(lb.leaveaccrued) FROM LeaveBalance lb WHERE lb.leaveType = :type")
    Double totalAccruedLeaveByType(@Param("type") LeaveType type);

    List<LeaveBalance> findByLeaveemployeeAndLeaveyear(Employee employee, Integer leaveyear);
    
//    List<LeaveBalance> findByLeaveemployee_EmpId(@Param("empId") Long empId);
//
//    List<LeaveBalance> findByLeaveemployee_EmpIdAndLeaveyear(
//            @Param("empId") Long empId,
//            @Param("year") Integer year);

//    List<LeaveBalance> findByLeaveemployee_EmpIdAndLeaveType(
//            @Param("empId") Long empId,
//            @Param("leaveType") LeaveBalance.LeaveType leaveType);
//    
// // Find leave balances for a specific employee
//    List<LeaveBalance> findByLeaveemployee_EmpId(Long empId);
//    
//    // Find leave balances for a specific employee and year
//    List<LeaveBalance> findByLeaveemployee_EmpIdAndLeaveyear(Long empId, Integer leaveyear);
//    
//    // Find leave balance by employee and leave type for a specific year
//    LeaveBalance findByLeaveemployee_EmpIdAndLeaveTypeAndLeaveyear(Long empId, LeaveBalance.LeaveType leaveType, Integer leaveyear);
    
    
 // Find leave balances for a specific employee
    List<LeaveBalance> findByLeaveemployee_EmpId(Long empId);

    // Find leave balances for a specific employee and year
    List<LeaveBalance> findByLeaveemployee_EmpIdAndLeaveyear(Long empId, Integer leaveyear);

    // Find leave balances for a specific employee and leave type
//    Optional<LeaveBalance> findByLeaveemployee_EmpIdAndLeaveType(Long empId, LeaveRequest.LeaveType leaveType);

    // Find leave balance for a specific employee, leave type, and year (unique record)
    LeaveBalance findByLeaveemployee_EmpIdAndLeaveTypeAndLeaveyear(Long empId, LeaveType leaveType, Integer leaveyear);

	List<LeaveBalance> findAll(Specification<LeaveBalance> spec);
	
//    List<LeaveBalance> findByLeaveemployee(Employee employee);
    
	Optional<LeaveBalance> findByLeaveemployeeAndLeaveTypeAndLeaveyear(Employee employee, LeaveType leaveType, Integer year);

}
