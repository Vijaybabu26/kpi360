package com.kpi360.service;

import com.kpi360.dto.LeaveBalanceDTO;
import com.kpi360.dto.LeaveRequestDTO;
import com.kpi360.model.Employee;
import com.kpi360.model.LeaveBalance;
import com.kpi360.model.LeaveRequest;
import com.kpi360.model.LeaveType;
import com.kpi360.repository.EmployeeRepository;
import com.kpi360.repository.LeaveBalanceRepository;
import com.kpi360.repository.LeaveRequestRepository;
import com.kpi360.repository.LeaveTypeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class LeaveManagementService {

    private static final Logger logger = LoggerFactory.getLogger(LeaveManagementService.class);

    @Autowired
    private LeaveBalanceRepository leaveBalanceRepository;

    @Autowired
    private LeaveRequestRepository leaveRequestRepository;

    @Autowired
    private LeaveTypeRepository leaveTypeRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    // Employee: View leave balances
    public List<LeaveBalanceDTO> getLeaveBalances(Long empId) {
        logger.debug("Fetching leave balances for employee ID: {}", empId);
        Employee employee = employeeRepository.findById(empId)
                .orElseThrow(() -> {
                    logger.error("Employee not found with ID: {}", empId);
                    return new IllegalArgumentException("Employee not found with ID: " + empId);
                });
        List<LeaveBalance> balances = leaveBalanceRepository.findByLeaveemployee(employee);
        logger.debug("Found {} leave balances for employee ID: {}", balances.size(), empId);
        return balances.stream()
                .map(b -> new LeaveBalanceDTO(
                        b.getLeavebalanceId(),
                        b.getLeaveType().getLeaveTypeId(),
                        b.getLeavebalance(),
                        b.getLeaveaccrued() != null ? b.getLeaveaccrued() : 0.0,
                        b.getLeaveused() != null ? b.getLeaveused() : 0.0,
                        b.getLeaveyear(),
                        b.getLeaveemployee().getEmpId(),
                        b.getLeavelastUpdated()
                ))
                .collect(Collectors.toList());
    }

    // Employee: View past leave requests
    public List<LeaveRequestDTO> getLeaveRequests(Long empId) {
        logger.debug("Fetching leave requests for employee ID: {}", empId);
        Employee employee = employeeRepository.findById(empId)
                .orElseThrow(() -> {
                    logger.error("Employee not found with ID: {}", empId);
                    return new IllegalArgumentException("Employee not found with ID: " + empId);
                });
        List<LeaveRequest> requests = leaveRequestRepository.findByLeavereqemployee(employee);
        logger.debug("Found {} leave requests for employee ID: {}", requests.size(), empId);
        return requests.stream()
                .map(r -> new LeaveRequestDTO(
                        r.getLeavereqId(),
                        r.getLeaveType().getLeaveTypeId(),
                        r.getLeavereqstartDate(),
                        r.getLeavereqendDate(),
                        r.getLeavereqreason(),
                        r.getLeavereqstatus().name(),
                        r.getLeavereqemployee().getEmpId(),
                        r.getLeavereqapprovedBy() != null ? r.getLeavereqapprovedBy().getEmpId() : null,
                        r.getLeavereqappliedOn(),
                        r.getLeavereqapprovedOn(),
                        r.getLeaverequpdatedon()
                ))
                .collect(Collectors.toList());
    }

    // Employee: Submit a new leave request
    @Transactional
    public LeaveRequestDTO submitLeaveRequest(Long empId, LeaveRequestDTO request) {
        logger.debug("Submitting leave request for employee ID: {}", empId);
        Employee employee = employeeRepository.findById(empId)
                .orElseThrow(() -> {
                    logger.error("Employee not found with ID: {}", empId);
                    return new IllegalArgumentException("Employee not found with ID: " + empId);
                });
        LeaveType leaveType = leaveTypeRepository.findById(request.getLeaveTypeId())
                .orElseThrow(() -> {
                    logger.error("Leave type not found with ID: {}", request.getLeaveTypeId());
                    return new IllegalArgumentException("Leave type not found with ID: " + request.getLeaveTypeId());
                });

        // Validate dates
        if (request.getStartDate().isAfter(request.getEndDate())) {
            logger.error("Invalid date range: startDate {} is after endDate {}", request.getStartDate(), request.getEndDate());
            throw new IllegalArgumentException("Start date cannot be after end date");
        }

        // Check leave balance
        LeaveBalance balance = leaveBalanceRepository.findByLeaveemployeeAndLeaveTypeAndLeaveyear(
                employee, leaveType, LocalDate.now().getYear())
                .orElseThrow(() -> {
                    logger.error("Leave balance not found for employee ID: {}, leaveTypeId: {}, year: {}",
                            empId, request.getLeaveTypeId(), LocalDate.now().getYear());
                    return new IllegalArgumentException("Leave balance not found for employee and leave type");
                });
        long daysRequested = ChronoUnit.DAYS.between(request.getStartDate(), request.getEndDate()) + 1;
        if (balance.getLeavebalance() < daysRequested) {
            logger.error("Insufficient leave balance: {} days available, {} days requested", balance.getLeavebalance(), daysRequested);
            throw new IllegalArgumentException("Insufficient leave balance: " + balance.getLeavebalance() + " days available");
        }

        // Create leave request
        LeaveRequest leaveRequest = new LeaveRequest();
        leaveRequest.setLeavereqemployee(employee);
        leaveRequest.setLeaveType(leaveType);
        leaveRequest.setLeavereqstartDate(request.getStartDate());
        leaveRequest.setLeavereqendDate(request.getEndDate());
        leaveRequest.setLeavereqreason(request.getReason());
        leaveRequest.setLeavereqstatus(LeaveRequest.Status.PENDING);
        leaveRequest.setLeavereqappliedOn(LocalDateTime.now());
        leaveRequest.setLeaverequpdatedon(LocalDateTime.now());

        LeaveRequest savedRequest = leaveRequestRepository.save(leaveRequest);
        logger.info("Leave request created with ID: {} for employee ID: {}", savedRequest.getLeavereqId(), empId);
        return new LeaveRequestDTO(
                savedRequest.getLeavereqId(),
                savedRequest.getLeaveType().getLeaveTypeId(),
                savedRequest.getLeavereqstartDate(),
                savedRequest.getLeavereqendDate(),
                savedRequest.getLeavereqreason(),
                savedRequest.getLeavereqstatus().name(),
                savedRequest.getLeavereqemployee().getEmpId(),
                null,
                savedRequest.getLeavereqappliedOn(),
                savedRequest.getLeavereqapprovedOn(),
                savedRequest.getLeaverequpdatedon()
        );
    }

    // Employee: Cancel a pending leave request
    @Transactional
    public LeaveRequestDTO cancelLeaveRequest(Long leaveId) {
        logger.debug("Cancelling leave request ID: {}", leaveId);
        LeaveRequest request = leaveRequestRepository.findById(leaveId)
                .orElseThrow(() -> {
                    logger.error("Leave request not found with ID: {}", leaveId);
                    return new IllegalArgumentException("Leave request not found with ID: " + leaveId);
                });
        if (request.getLeavereqstatus() != LeaveRequest.Status.PENDING) {
            logger.error("Leave request ID: {} is not PENDING, current status: {}", leaveId, request.getLeavereqstatus());
            throw new IllegalArgumentException("Only pending requests can be cancelled");
        }

        // Verify employee authorization
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        Employee currentEmployee = employeeRepository.findByEmpemail(currentUsername)
                .orElseThrow(() -> {
                    logger.error("Authenticated employee not found with email: {}", currentUsername);
                    return new AccessDeniedException("Authenticated employee not found");
                });

        boolean isAdmin = hasAdminRole();
        if (!currentEmployee.getEmpId().equals(request.getLeavereqemployee().getEmpId()) && !isAdmin) {
            logger.error("Employee ID: {} is not authorized to cancel leave request ID: {}", currentEmployee.getEmpId(), leaveId);
            throw new AccessDeniedException("Not authorized to cancel this leave request");
        }

        request.setLeavereqstatus(LeaveRequest.Status.CANCELLED);
        request.setLeaverequpdatedon(LocalDateTime.now());
        LeaveRequest savedRequest = leaveRequestRepository.save(request);
        logger.info("Leave request ID: {} cancelled by employee ID: {}", leaveId, currentEmployee.getEmpId());
        return new LeaveRequestDTO(
                savedRequest.getLeavereqId(),
                savedRequest.getLeaveType().getLeaveTypeId(),
                savedRequest.getLeavereqstartDate(),
                savedRequest.getLeavereqendDate(),
                savedRequest.getLeavereqreason(),
                savedRequest.getLeavereqstatus().name(),
                savedRequest.getLeavereqemployee().getEmpId(),
                savedRequest.getLeavereqapprovedBy() != null ? savedRequest.getLeavereqapprovedBy().getEmpId() : null,
                savedRequest.getLeavereqappliedOn(),
                savedRequest.getLeavereqapprovedOn(),
                savedRequest.getLeaverequpdatedon()
        );
    }

    // Admin: Update leave balance
    @Transactional
    public LeaveBalanceDTO updateLeaveBalance(Long empId, LeaveBalanceDTO request) {
        logger.debug("Updating leave balance for employee ID: {}", empId);
        Employee employee = employeeRepository.findById(empId)
                .orElseThrow(() -> {
                    logger.error("Employee not found with ID: {}", empId);
                    return new IllegalArgumentException("Employee not found with ID: " + empId);
                });
        LeaveType leaveType = leaveTypeRepository.findById(request.getLeaveTypeId())
                .orElseThrow(() -> {
                    logger.error("Leave type not found with ID: {}", request.getLeaveTypeId());
                    return new IllegalArgumentException("Leave type not found with ID: " + request.getLeaveTypeId());
                });

        // Verify admin authorization
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        Employee currentEmployee = employeeRepository.findByEmpemail(currentUsername)
                .orElseThrow(() -> {
                    logger.error("Authenticated employee not found with email: {}", currentUsername);
                    return new AccessDeniedException("Authenticated employee not found");
                });
        if (!hasAdminRole()) {
            logger.error("Employee ID: {} is not authorized to update leave balance", currentEmployee.getEmpId());
            throw new AccessDeniedException("Not authorized to update leave balance");
        }

        LeaveBalance balance = leaveBalanceRepository.findByLeaveemployeeAndLeaveTypeAndLeaveyear(
                employee, leaveType, request.getYear())
                .orElseGet(() -> {
                    logger.debug("Creating new leave balance for employee ID: {}, leaveTypeId: {}, year: {}",
                            empId, request.getLeaveTypeId(), request.getYear());
                    LeaveBalance newBalance = new LeaveBalance();
                    newBalance.setLeaveemployee(employee);
                    newBalance.setLeaveType(leaveType);
                    newBalance.setLeaveyear(request.getYear());
                    return newBalance;
                });

        balance.setLeavebalance(request.getBalance());
        balance.setLeaveaccrued(request.getAccrued() != null ? request.getAccrued() : 0.0);
        balance.setLeaveused(request.getUsed() != null ? request.getUsed() : 0.0);
        balance.setLeavelastUpdated(LocalDateTime.now());
        LeaveBalance savedBalance = leaveBalanceRepository.save(balance);
        logger.info("Leave balance updated for employee ID: {}, leaveTypeId: {}, year: {}",
                empId, savedBalance.getLeaveType().getLeaveTypeId(), savedBalance.getLeaveyear());
        return new LeaveBalanceDTO(
                savedBalance.getLeavebalanceId(),
                savedBalance.getLeaveType().getLeaveTypeId(),
                savedBalance.getLeavebalance(),
                savedBalance.getLeaveaccrued(),
                savedBalance.getLeaveused(),
                savedBalance.getLeaveyear(),
                savedBalance.getLeaveemployee().getEmpId(),
                savedBalance.getLeavelastUpdated()
        );
    }

    // Admin: View pending leave requests for company
    public List<LeaveRequestDTO> getPendingLeaveRequests(Long companyId, String status) {
        logger.debug("Fetching leave requests for company ID: {} with status: {}", companyId, status);
        LeaveRequest.Status leaveStatus;
        try {
            leaveStatus = LeaveRequest.Status.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            logger.error("Invalid leave request status: {}", status);
            throw new IllegalArgumentException("Invalid status: " + status);
        }
        List<LeaveRequest> requests = leaveRequestRepository.findByLeavereqemployee_empcompany_CompanyIdAndLeavereqstatus(companyId, leaveStatus);
        logger.debug("Found {} leave requests for company ID: {}", requests.size(), companyId);
        return requests.stream()
                .map(r -> new LeaveRequestDTO(
                        r.getLeavereqId(),
                        r.getLeaveType().getLeaveTypeId(),
                        r.getLeavereqstartDate(),
                        r.getLeavereqendDate(),
                        r.getLeavereqreason(),
                        r.getLeavereqstatus().name(),
                        r.getLeavereqemployee().getEmpId(),
                        r.getLeavereqapprovedBy() != null ? r.getLeavereqapprovedBy().getEmpId() : null,
                        r.getLeavereqappliedOn(),
                        r.getLeavereqapprovedOn(),
                        r.getLeaverequpdatedon()
                ))
                .collect(Collectors.toList());
    }

    // Admin: Approve a leave request
    @Transactional
    public LeaveRequestDTO approveLeaveRequest(Long leaveId) {
        logger.debug("Approving leave request ID: {}", leaveId);
        LeaveRequest request = leaveRequestRepository.findById(leaveId)
                .orElseThrow(() -> {
                    logger.error("Leave request not found with ID: {}", leaveId);
                    return new IllegalArgumentException("Leave request not found with ID: " + leaveId);
                });
        if (request.getLeavereqstatus() != LeaveRequest.Status.PENDING) {
            logger.error("Leave request ID: {} is not PENDING, current status: {}", leaveId, request.getLeavereqstatus());
            throw new IllegalArgumentException("Only pending requests can be approved");
        }

        // Verify admin authorization
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        Employee currentEmployee = employeeRepository.findByEmpemail(currentUsername)
                .orElseThrow(() -> {
                    logger.error("Authenticated employee not found with email: {}", currentUsername);
                    return new AccessDeniedException("Authenticated employee not found");
                });
        if (!hasAdminRole()) {
            logger.error("Employee ID: {} is not authorized to approve leave request ID: {}", currentEmployee.getEmpId(), leaveId);
            throw new AccessDeniedException("Not authorized to approve leave request");
        }

        // Update leave balance
        long days = ChronoUnit.DAYS.between(request.getLeavereqstartDate(), request.getLeavereqendDate()) + 1;
        LeaveBalance balance = leaveBalanceRepository.findByLeaveemployeeAndLeaveTypeAndLeaveyear(
                request.getLeavereqemployee(), request.getLeaveType(), LocalDate.now().getYear())
                .orElseThrow(() -> {
                    logger.error("Leave balance not found for employee ID: {}, leaveTypeId: {}, year: {}",
                            request.getLeavereqemployee().getEmpId(), request.getLeaveType().getLeaveTypeId(), LocalDate.now().getYear());
                    return new IllegalArgumentException("Leave balance not found");
                });
        if (balance.getLeavebalance() < days) {
            logger.error("Insufficient leave balance: {} days available, {} days requested", balance.getLeavebalance(), days);
            throw new IllegalArgumentException("Insufficient leave balance: " + balance.getLeavebalance() + " days available");
        }

        balance.setLeaveused(balance.getLeaveused() + days);
        balance.setLeavebalance(balance.getLeavebalance() - days);
        balance.setLeavelastUpdated(LocalDateTime.now());
        leaveBalanceRepository.save(balance);

        request.setLeavereqstatus(LeaveRequest.Status.APPROVED);
        request.setLeavereqapprovedOn(LocalDateTime.now());
        request.setLeavereqapprovedBy(currentEmployee);
        request.setLeaverequpdatedon(LocalDateTime.now());
        LeaveRequest savedRequest = leaveRequestRepository.save(request);
        logger.info("Leave request ID: {} approved by employee ID: {}", leaveId, currentEmployee.getEmpId());
        return new LeaveRequestDTO(
                savedRequest.getLeavereqId(),
                savedRequest.getLeaveType().getLeaveTypeId(),
                savedRequest.getLeavereqstartDate(),
                savedRequest.getLeavereqendDate(),
                savedRequest.getLeavereqreason(),
                savedRequest.getLeavereqstatus().name(),
                savedRequest.getLeavereqemployee().getEmpId(),
                savedRequest.getLeavereqapprovedBy() != null ? savedRequest.getLeavereqapprovedBy().getEmpId() : null,
                savedRequest.getLeavereqappliedOn(),
                savedRequest.getLeavereqapprovedOn(),
                savedRequest.getLeaverequpdatedon()
        );
    }

    // Admin: Reject a leave request
    @Transactional
    public LeaveRequestDTO rejectLeaveRequest(Long leaveId) {
        logger.debug("Rejecting leave request ID: {}", leaveId);
        LeaveRequest request = leaveRequestRepository.findById(leaveId)
                .orElseThrow(() -> {
                    logger.error("Leave request not found with ID: {}", leaveId);
                    return new IllegalArgumentException("Leave request not found with ID: " + leaveId);
                });
        if (request.getLeavereqstatus() != LeaveRequest.Status.PENDING) {
            logger.error("Leave request ID: {} is not PENDING, current status: {}", leaveId, request.getLeavereqstatus());
            throw new IllegalArgumentException("Only pending requests can be rejected");
        }

        // Verify admin authorization
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        Employee currentEmployee = employeeRepository.findByEmpemail(currentUsername)
                .orElseThrow(() -> {
                    logger.error("Authenticated employee not found with email: {}", currentUsername);
                    return new AccessDeniedException("Authenticated employee not found");
                });
        if (!hasAdminRole()) {
            logger.error("Employee ID: {} is not authorized to reject leave request ID: {}", currentEmployee.getEmpId(), leaveId);
            throw new AccessDeniedException("Not authorized to reject leave request");
        }

        request.setLeavereqstatus(LeaveRequest.Status.REJECTED);
        request.setLeavereqapprovedOn(LocalDateTime.now());
        request.setLeavereqapprovedBy(currentEmployee);
        request.setLeaverequpdatedon(LocalDateTime.now());
        LeaveRequest savedRequest = leaveRequestRepository.save(request);
        logger.info("Leave request ID: {} rejected by employee ID: {}", leaveId, currentEmployee.getEmpId());
        return new LeaveRequestDTO(
                savedRequest.getLeavereqId(),
                savedRequest.getLeaveType().getLeaveTypeId(),
                savedRequest.getLeavereqstartDate(),
                savedRequest.getLeavereqendDate(),
                savedRequest.getLeavereqreason(),
                savedRequest.getLeavereqstatus().name(),
                savedRequest.getLeavereqemployee().getEmpId(),
                savedRequest.getLeavereqapprovedBy() != null ? savedRequest.getLeavereqapprovedBy().getEmpId() : null,
                savedRequest.getLeavereqappliedOn(),
                savedRequest.getLeavereqapprovedOn(),
                savedRequest.getLeaverequpdatedon()
        );
    }

    // Admin: Create a leave request on behalf of an employee
    @Transactional
    public LeaveRequestDTO createAdminLeaveRequest(Long empId, LeaveRequestDTO request) {
        logger.debug("Creating admin leave request for employee ID: {}", empId);
        // Verify admin authorization
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        Employee currentEmployee = employeeRepository.findByEmpemail(currentUsername)
                .orElseThrow(() -> {
                    logger.error("Authenticated employee not found with email: {}", currentUsername);
                    return new AccessDeniedException("Authenticated employee not found");
                });
        if (!hasAdminRole()) {
            logger.error("Employee ID: {} is not authorized to create leave request", currentEmployee.getEmpId());
            throw new AccessDeniedException("Not authorized to create leave request");
        }

        // Reuse submitLeaveRequest logic
        LeaveRequestDTO savedRequest = submitLeaveRequest(empId, request);
        LeaveRequest entity = leaveRequestRepository.findById(savedRequest.getLeaveId())
                .orElseThrow(() -> {
                    logger.error("Failed to retrieve created leave request ID: {}", savedRequest.getLeaveId());
                    return new IllegalArgumentException("Failed to retrieve created leave request");
                });
        entity.setLeavereqapprovedBy(currentEmployee);
        entity.setLeaverequpdatedon(LocalDateTime.now());
        leaveRequestRepository.save(entity);
        savedRequest.setApprovedById(currentEmployee.getEmpId());
        logger.info("Admin leave request ID: {} created for employee ID: {} by admin ID: {}",
                savedRequest.getLeaveId(), empId, currentEmployee.getEmpId());
        return savedRequest;
    }

    // Helper method to check if the authenticated user has admin role
    private boolean hasAdminRole() {
        return SecurityContextHolder.getContext().getAuthentication().getAuthorities()
                .stream().anyMatch(auth -> auth.getAuthority().equals("ADMIN"));
    }
}