package com.kpi360.controller;

import com.kpi360.model.LeaveType;
import com.kpi360.service.LeaveTypeService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/leave-types")
public class LeaveTypeController {

    private final LeaveTypeService leaveTypeService;

    public LeaveTypeController(LeaveTypeService leaveTypeService) {
        this.leaveTypeService = leaveTypeService;
    }

    @PostMapping("/company/{companyId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> addLeaveType(
            @PathVariable Long companyId,
            @RequestParam Long changedByEmpId,
            @Valid @RequestBody CreateLeaveTypeRequest request) {
        try {
            LeaveType leaveType = leaveTypeService.createLeaveType(
                    companyId, request.getLeaveTypeName(), request.getDescription(), changedByEmpId);
            return new ResponseEntity<>(leaveType, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(new ErrorResponse(e.getMessage()), HttpStatus.BAD_REQUEST);
        } catch (SecurityException e) {
            return new ResponseEntity<>(new ErrorResponse(e.getMessage()), HttpStatus.FORBIDDEN);
        }
    }

    @GetMapping("/company/{companyId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    public ResponseEntity<?> getAllLeaveTypesByCompany(@PathVariable Long companyId) {
        try {
            List<LeaveType> leaveTypes = leaveTypeService.getAllLeaveTypesByCompanyId(companyId);
            return new ResponseEntity<>(leaveTypes, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(new ErrorResponse(e.getMessage()), HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping("/{leaveTypeId}/company/{companyId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    public ResponseEntity<?> getLeaveTypeById(
            @PathVariable Long leaveTypeId,
            @PathVariable Long companyId) {
        try {
            Optional<LeaveType> leaveTypeOptional = leaveTypeService.getLeaveTypeById(leaveTypeId, companyId);
            if (leaveTypeOptional.isPresent()) {
                return new ResponseEntity<>(leaveTypeOptional.get(), HttpStatus.OK);
            } else {
                return new ResponseEntity<>(new ErrorResponse("Leave type not found or does not belong to the specified company"), HttpStatus.NOT_FOUND);
            }
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(new ErrorResponse(e.getMessage()), HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return new ResponseEntity<>(new ErrorResponse("An unexpected error occurred"), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PutMapping("/{leaveTypeId}/company/{companyId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateLeaveType(
            @PathVariable Long leaveTypeId,
            @PathVariable Long companyId,
            @RequestParam Long changedByEmpId,
            @Valid @RequestBody UpdateLeaveTypeRequest request) {
        try {
            Optional<LeaveType> updatedLeaveType = leaveTypeService.updateLeaveType(
                    leaveTypeId, companyId, request.getLeaveTypeName(),
                    request.getDescription(), request.isActive(), changedByEmpId);
            if (updatedLeaveType.isPresent()) {
                return new ResponseEntity<>(updatedLeaveType.get(), HttpStatus.OK);
            } else {
                return new ResponseEntity<>(new ErrorResponse("Leave type not found or does not belong to the specified company"), HttpStatus.NOT_FOUND);
            }
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(new ErrorResponse(e.getMessage()), HttpStatus.BAD_REQUEST);
        } catch (SecurityException e) {
            return new ResponseEntity<>(new ErrorResponse(e.getMessage()), HttpStatus.FORBIDDEN);
        } catch (Exception e) {
            return new ResponseEntity<>(new ErrorResponse("An unexpected error occurred"), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @DeleteMapping("/{leaveTypeId}/company/{companyId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteLeaveType(
            @PathVariable Long leaveTypeId,
            @PathVariable Long companyId,
            @RequestParam Long changedByEmpId) {
        try {
            boolean isDeleted = leaveTypeService.deleteLeaveType(leaveTypeId, companyId, changedByEmpId);
            if (isDeleted) {
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            } else {
                return new ResponseEntity<>(new ErrorResponse("Leave type not found or does not belong to the specified company"), HttpStatus.NOT_FOUND);
            }
        } catch (SecurityException e) {
            return new ResponseEntity<>(new ErrorResponse(e.getMessage()), HttpStatus.FORBIDDEN);
        }
    }

    // Inner classes for request payloads
    public static class CreateLeaveTypeRequest {
        private String leaveTypeName;
        private String description;

        public String getLeaveTypeName() {
            return leaveTypeName;
        }

        public void setLeaveTypeName(String leaveTypeName) {
            this.leaveTypeName = leaveTypeName;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }
    }

    public static class UpdateLeaveTypeRequest {
        private String leaveTypeName;
        private String description;
        private boolean active;

        public String getLeaveTypeName() {
            return leaveTypeName;
        }

        public void setLeaveTypeName(String leaveTypeName) {
            this.leaveTypeName = leaveTypeName;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public boolean isActive() {
            return active;
        }

        public void setActive(boolean active) {
            this.active = active;
        }
    }

    // Error response class for better error handling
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
}