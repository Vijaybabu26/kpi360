package com.kpi360.repository;

import com.kpi360.model.Company;
import com.kpi360.model.LeaveType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LeaveTypeRepository extends JpaRepository<LeaveType, Long> {

    // Get all leave types for a company
    List<LeaveType> findByCompany_CompanyId(Long companyId);
    
    Optional<LeaveType> findByLeaveTypeName(String leaveTypeName);

    // Get all active/inactive leave types for a company
    List<LeaveType> findByCompany_CompanyIdAndActive(Long companyId, boolean active);

    // Find a leave type by ID, companyId, and active flag
    Optional<LeaveType> findByLeaveTypeIdAndCompany_CompanyIdAndActive(Long leaveTypeId, Long companyId, boolean active);
    
    // Find a leave type by ID, companyId, and active flag
    Optional<LeaveType> findByLeaveTypeIdAndCompany_CompanyId(Long leaveTypeId, Long companyId);
    
    // Check if a leave type exists for a given company
    boolean existsByLeaveTypeNameAndCompany_CompanyId(String leaveTypeName, Long companyId);

//	Optional<Company> findByLeaveTypeIdAndCompany_CompanyId(Long leaveTypeId, Long companyId);
}
