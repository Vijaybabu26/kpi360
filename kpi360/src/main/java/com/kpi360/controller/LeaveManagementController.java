package com.kpi360.controller;

import com.kpi360.dto.LeaveBalanceDTO;
import com.kpi360.dto.LeaveRequestDTO;
import com.kpi360.service.LeaveManagementService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/employees-leave")
public class LeaveManagementController {

    private static final Logger logger = LoggerFactory.getLogger(LeaveManagementController.class);

    @Autowired
    private LeaveManagementService leaveManagementService;

    public static class ErrorResponse {
        private String message;

        public ErrorResponse(String message) {
            this.message = message;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }
    }

    // Employee: View leave balances
    @GetMapping("/{empId}/leaves/balance")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'EMPLOYEE')")
    public ResponseEntity<?> getLeaveBalances(
            @PathVariable Long empId,
            @RequestParam(name = "year", required = false) Integer year) {
        logger.debug("Fetching leave balances for employee ID: {}, year: {}", empId, year);
        try {
            List<LeaveBalanceDTO> balances = leaveManagementService.getLeaveBalances(empId);
            if (year != null) {
                balances = balances.stream()
                        .filter(b -> b.getYear() == year)
                        .toList();
            }
            logger.info("Retrieved {} leave balances for employee ID: {}", balances.size(), empId);
            return new ResponseEntity<>(balances, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            logger.error("Error fetching leave balances for employee ID: {}: {}", empId, e.getMessage());
            return new ResponseEntity<>(new ErrorResponse(e.getMessage()), HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            logger.error("Unexpected error fetching leave balances for employee ID: {}", empId, e);
            return new ResponseEntity<>(new ErrorResponse("An unexpected error occurred"), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // Employee: View past leave requests
    @GetMapping("/{empId}/leaves/requests")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'EMPLOYEE')")
    public ResponseEntity<?> getLeaveRequests(
            @PathVariable Long empId,
            @RequestParam(name = "startDate", required = false) String startDate,
            @RequestParam(name = "endDate", required = false) String endDate) {
        logger.debug("Fetching leave requests for employee ID: {}, startDate: {}, endDate: {}", empId, startDate, endDate);
        try {
            List<LeaveRequestDTO> requests = leaveManagementService.getLeaveRequests(empId);
            if (startDate != null && !startDate.isEmpty()) {
                requests = requests.stream()
                        .filter(r -> !r.getStartDate().isBefore(java.time.LocalDate.parse(startDate)))
                        .toList();
            }
            if (endDate != null && !endDate.isEmpty()) {
                requests = requests.stream()
                        .filter(r -> !r.getEndDate().isAfter(java.time.LocalDate.parse(endDate)))
                        .toList();
            }
            logger.info("Retrieved {} leave requests for employee ID: {}", requests.size(), empId);
            return new ResponseEntity<>(requests, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            logger.error("Error fetching leave requests for employee ID: {}: {}", empId, e.getMessage());
            return new ResponseEntity<>(new ErrorResponse(e.getMessage()), HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            logger.error("Unexpected error fetching leave requests for employee ID: {}", empId, e);
            return new ResponseEntity<>(new ErrorResponse("An unexpected error occurred"), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // Employee: Submit a new leave request
    @PostMapping("/{empId}/leaves/request")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'EMPLOYEE')")
    public ResponseEntity<?> submitLeaveRequest(
            @PathVariable Long empId,
            @Valid @RequestBody LeaveRequestDTO request) {
        logger.debug("Submitting leave request for employee ID: {}", empId);
        try {
            LeaveRequestDTO response = leaveManagementService.submitLeaveRequest(empId, request);
            logger.info("Leave request created with ID: {} for employee ID: {}", response.getLeaveId(), empId);
            return new ResponseEntity<>(response, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            logger.error("Error submitting leave request for employee ID: {}: {}", empId, e.getMessage());
            return new ResponseEntity<>(new ErrorResponse(e.getMessage()), HttpStatus.BAD_REQUEST);
        } catch (AccessDeniedException e) {
            logger.error("Access denied submitting leave request for employee ID: {}: {}", empId, e.getMessage());
            return new ResponseEntity<>(new ErrorResponse(e.getMessage()), HttpStatus.FORBIDDEN);
        } catch (Exception e) {
            logger.error("Unexpected error submitting leave request for employee ID: {}", empId, e);
            return new ResponseEntity<>(new ErrorResponse("An unexpected error occurred"), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // Employee: Cancel a pending leave request
    @PutMapping("/leaves/{leaveId}/cancel")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'EMPLOYEE')")
    public ResponseEntity<?> cancelLeaveRequest(@PathVariable Long leaveId) {
        logger.debug("Cancelling leave request ID: {}", leaveId);
        try {
            LeaveRequestDTO response = leaveManagementService.cancelLeaveRequest(leaveId);
            logger.info("Leave request ID: {} cancelled", leaveId);
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            logger.error("Error cancelling leave request ID: {}: {}", leaveId, e.getMessage());
            return new ResponseEntity<>(new ErrorResponse(e.getMessage()), HttpStatus.BAD_REQUEST);
        } catch (AccessDeniedException e) {
            logger.error("Access denied cancelling leave request ID: {}: {}", leaveId, e.getMessage());
            return new ResponseEntity<>(new ErrorResponse(e.getMessage()), HttpStatus.FORBIDDEN);
        } catch (Exception e) {
            logger.error("Unexpected error cancelling leave request ID: {}", leaveId, e);
            return new ResponseEntity<>(new ErrorResponse("An unexpected error occurred"), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // Admin: Adjust/override leave balance
    @PutMapping("/{empId}/leaves/balance/update")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<?> updateLeaveBalance(
            @PathVariable Long empId,
            @Valid @RequestBody LeaveBalanceDTO request) {
        logger.debug("Updating leave balance for employee ID: {}", empId);
        try {
            LeaveBalanceDTO response = leaveManagementService.updateLeaveBalance(empId, request);
            logger.info("Leave balance updated for employee ID: {}", empId);
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            logger.error("Error updating leave balance for employee ID: {}: {}", empId, e.getMessage());
            return new ResponseEntity<>(new ErrorResponse(e.getMessage()), HttpStatus.BAD_REQUEST);
        } catch (AccessDeniedException e) {
            logger.error("Access denied updating leave balance for employee ID: {}: {}", empId, e.getMessage());
            return new ResponseEntity<>(new ErrorResponse(e.getMessage()), HttpStatus.FORBIDDEN);
        } catch (Exception e) {
            logger.error("Unexpected error updating leave balance for employee ID: {}", empId, e);
            return new ResponseEntity<>(new ErrorResponse("An unexpected error occurred"), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // Admin: View all pending leave requests for company
    @GetMapping("/companies/{companyId}/leaves/requests")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<?> getPendingLeaveRequests(
            @PathVariable Long companyId,
            @RequestParam(name = "status", defaultValue = "PENDING") String status) {
        logger.debug("Fetching pending leave requests for company ID: {}, status: {}", companyId, status);
        try {
            List<LeaveRequestDTO> requests = leaveManagementService.getPendingLeaveRequests(companyId, status);
            logger.info("Retrieved {} leave requests for company ID: {}", requests.size(), companyId);
            return new ResponseEntity<>(requests, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            logger.error("Error fetching pending leave requests for company ID: {}: {}", companyId, e.getMessage());
            return new ResponseEntity<>(new ErrorResponse(e.getMessage()), HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            logger.error("Unexpected error fetching pending leave requests for company ID: {}", companyId, e);
            return new ResponseEntity<>(new ErrorResponse("An unexpected error occurred"), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // Admin: Approve a leave request
    @PutMapping("/leaves/{leaveId}/approve")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<?> approveLeaveRequest(@PathVariable Long leaveId) {
        logger.debug("Approving leave request ID: {}", leaveId);
        try {
            LeaveRequestDTO response = leaveManagementService.approveLeaveRequest(leaveId);
            logger.info("Leave request ID: {} approved", leaveId);
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            logger.error("Error approving leave request ID: {}: {}", leaveId, e.getMessage());
            return new ResponseEntity<>(new ErrorResponse(e.getMessage()), HttpStatus.BAD_REQUEST);
        } catch (AccessDeniedException e) {
            logger.error("Access denied approving leave request ID: {}: {}", leaveId, e.getMessage());
            return new ResponseEntity<>(new ErrorResponse(e.getMessage()), HttpStatus.FORBIDDEN);
        } catch (Exception e) {
            logger.error("Unexpected error approving leave request ID: {}", leaveId, e);
            return new ResponseEntity<>(new ErrorResponse("An unexpected error occurred"), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // Admin: Reject a leave request
    @PutMapping("/leaves/{leaveId}/reject")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<?> rejectLeaveRequest(@PathVariable Long leaveId) {
        logger.debug("Rejecting leave request ID: {}", leaveId);
        try {
            LeaveRequestDTO response = leaveManagementService.rejectLeaveRequest(leaveId);
            logger.info("Leave request ID: {} rejected", leaveId);
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            logger.error("Error rejecting leave request ID: {}: {}", leaveId, e.getMessage());
            return new ResponseEntity<>(new ErrorResponse(e.getMessage()), HttpStatus.BAD_REQUEST);
        } catch (AccessDeniedException e) {
            logger.error("Access denied rejecting leave request ID: {}: {}", leaveId, e.getMessage());
            return new ResponseEntity<>(new ErrorResponse(e.getMessage()), HttpStatus.FORBIDDEN);
        } catch (Exception e) {
            logger.error("Unexpected error rejecting leave request ID: {}", leaveId, e);
            return new ResponseEntity<>(new ErrorResponse("An unexpected error occurred"), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // Admin: Create a leave request on behalf of an employee
    @PostMapping("/{empId}/leaves/admin-request")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<?> createAdminLeaveRequest(
            @PathVariable Long empId,
            @Valid @RequestBody LeaveRequestDTO request) {
        logger.debug("Creating admin leave request for employee ID: {}", empId);
        try {
            LeaveRequestDTO response = leaveManagementService.createAdminLeaveRequest(empId, request);
            logger.info("Admin leave request created with ID: {} for employee ID: {}", response.getLeaveId(), empId);
            return new ResponseEntity<>(response, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            logger.error("Error creating admin leave request for employee ID: {}: {}", empId, e.getMessage());
            return new ResponseEntity<>(new ErrorResponse(e.getMessage()), HttpStatus.BAD_REQUEST);
        } catch (AccessDeniedException e) {
            logger.error("Access denied creating admin leave request for employee ID: {}: {}", empId, e.getMessage());
            return new ResponseEntity<>(new ErrorResponse(e.getMessage()), HttpStatus.FORBIDDEN);
        } catch (Exception e) {
            logger.error("Unexpected error creating admin leave request for employee ID: {}", empId, e);
            return new ResponseEntity<>(new ErrorResponse("An unexpected error occurred"), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}