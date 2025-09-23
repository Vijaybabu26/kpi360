package com.kpi360.service;

import com.kpi360.model.Company;
import com.kpi360.model.LeaveType;
import com.kpi360.repository.CompanyRepository;
import com.kpi360.repository.LeaveTypeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class LeaveTypeService {

    private final LeaveTypeRepository leaveTypeRepository;
    private final CompanyRepository companyRepository;

    public LeaveTypeService(LeaveTypeRepository leaveTypeRepository, CompanyRepository companyRepository) {
        this.leaveTypeRepository = leaveTypeRepository;
        this.companyRepository = companyRepository;
    }

    public LeaveType createLeaveType(Long companyId, String leaveTypeName, String description, Long changedByEmpId) {
        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new IllegalArgumentException("Company with ID " + companyId + " not found"));

        if (leaveTypeName == null || leaveTypeName.trim().isEmpty()) {
            throw new IllegalArgumentException("Leave type name is required");
        }

        if (leaveTypeRepository.existsByLeaveTypeNameAndCompany_CompanyId(leaveTypeName.trim(), companyId)) {
            throw new IllegalArgumentException("Leave type with name '" + leaveTypeName + "' already exists for this company");
        }

        // TODO: Validate changedByEmpId (e.g., check if employee exists and has permissions)

        LeaveType leaveType = new LeaveType();
        leaveType.setCompany(company);
        leaveType.setLeaveTypeName(leaveTypeName.trim());
        leaveType.setDescription(description != null ? description.trim() : null);
        leaveType.setActive(true);
        leaveType.setCreatedOn(LocalDateTime.now());
        leaveType.setUpdatedOn(LocalDateTime.now());
        return leaveTypeRepository.save(leaveType);
    }

    public List<LeaveType> getAllLeaveTypesByCompanyId(Long companyId) {
        if (!companyRepository.existsById(companyId)) {
            throw new IllegalArgumentException("Company with ID " + companyId + " not found");
        }
        // Return all active leave types for the company
        return leaveTypeRepository.findByCompany_CompanyId(companyId);
    }

    public Optional<LeaveType> getLeaveTypeById(Long leaveTypeId, Long companyId) {
        if (!companyRepository.existsById(companyId)) {
            throw new IllegalArgumentException("Company with ID " + companyId + " not found");
        }
        // Fetch leave type with company and active status validation
        return leaveTypeRepository.findByLeaveTypeIdAndCompany_CompanyIdAndActive(leaveTypeId, companyId, true);
    }

    public Optional<LeaveType> updateLeaveType(Long leaveTypeId, Long companyId, String leaveTypeName, String description, boolean active, Long changedByEmpId) {
        if (!companyRepository.existsById(companyId)) {
            throw new IllegalArgumentException("Company with ID " + companyId + " not found");
        }

        // TODO: Validate changedByEmpId (e.g., check if employee exists and has permissions)

        return leaveTypeRepository.findByLeaveTypeIdAndCompany_CompanyId(leaveTypeId, companyId).map(leaveType -> {
            if (leaveTypeName != null && leaveTypeName.trim().isEmpty()) {
                throw new IllegalArgumentException("Leave type name cannot be empty");
            }

            if (leaveTypeName != null && !leaveTypeName.trim().equalsIgnoreCase(leaveType.getLeaveTypeName()) &&
                leaveTypeRepository.existsByLeaveTypeNameAndCompany_CompanyId(leaveTypeName.trim(), companyId)) {
                throw new IllegalArgumentException("Leave type with name '" + leaveTypeName + "' already exists for this company");
            }

            if (leaveTypeName != null) {
                leaveType.setLeaveTypeName(leaveTypeName.trim());
            }
            if (description != null) {
                leaveType.setDescription(description.trim());
            }
            leaveType.setActive(active);
            leaveType.setUpdatedOn(LocalDateTime.now());
            return leaveTypeRepository.save(leaveType);
        });
    }

    public boolean deleteLeaveType(Long leaveTypeId, Long companyId, Long changedByEmpId) {
        if (!companyRepository.existsById(companyId)) {
            throw new IllegalArgumentException("Company with ID " + companyId + " not found");
        }

        // TODO: Validate changedByEmpId (e.g., check if employee exists and has permissions)

        return leaveTypeRepository.findByLeaveTypeIdAndCompany_CompanyIdAndActive(leaveTypeId, companyId, true).map(leaveType -> {
            leaveType.setActive(false);
            leaveType.setUpdatedOn(LocalDateTime.now());
            leaveTypeRepository.save(leaveType);
            return true;
        }).orElse(false);
    }
}