package com.kpi360.repository;

import com.kpi360.model.Employee;
import com.kpi360.model.LeaveRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {
//
//    List<LeaveRequest> findByLeavereqemployee_EmpId(@Param("empId") Long empId);
//
//    Page<LeaveRequest> findByLeavereqemployee_EmpIdAndLeavereqemployee_Empcompany_CompanyId(
//            @Param("empId") Long empId,
//            @Param("companyId") Long companyId,
//            Pageable pageable);
//
//    @Query("SELECT lr FROM LeaveRequest lr WHERE lr.leavereqemployee.empcompany.companyId = :companyId " +
//           "AND (:status IS NULL OR lr.leavereqstatus = :status) " +
//           "AND (:leaveType IS NULL OR lr.leavereqType = :leaveType)")
//    Page<LeaveRequest> searchLeaveRequests(
//            @Param("companyId") Long companyId,
//            @Param("status") LeaveRequest.Status status,
//            @Param("leaveType") LeaveRequest.LeaveType leaveType,
//            Pageable pageable);
	// Find all leave requests for a specific employee
    List<LeaveRequest> findByLeavereqemployee_EmpId(Long empId);
    
    // Find leave requests by employee and date range
    @Query("SELECT lr FROM LeaveRequest lr WHERE lr.leavereqemployee.empId = :empId AND lr.leavereqstartDate >= :startDate AND lr.leavereqendDate <= :endDate")
    List<LeaveRequest> findByLeavereqemployee_EmpIdAndDateRange(
            @Param("empId") Long empId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);
    
    // Find leave requests by status (e.g., PENDING, APPROVED)
    List<LeaveRequest> findByLeavereqemployee_EmpIdAndLeavereqstatus(Long empId, LeaveRequest.Status status);

	List<LeaveRequest> findAll(Specification<LeaveRequest> spec);
	List<LeaveRequest> findByLeavereqemployee(Employee employee);
	List<LeaveRequest> findByLeavereqemployee_empcompany_CompanyIdAndLeavereqstatus(Long companyId, LeaveRequest.Status status);

}
