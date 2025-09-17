
package com.kpi360.controller;

import java.util.HashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.kpi360.model.Company;
import com.kpi360.model.Employee;
import com.kpi360.model.EmployeeRole;
import com.kpi360.model.LeaveBalance;
import com.kpi360.model.Role;
import com.kpi360.dto.CompanyRegistrationRequest;
import com.kpi360.dto.CompanyUpdateRequest;
import com.kpi360.dto.LoginRequest;
import com.kpi360.dto.LogoutRequest;
import com.kpi360.dto.RefreshRequest;
import com.kpi360.model.AuditLog;
import com.kpi360.model.Department;
import com.kpi360.service.CompanyService;

import jakarta.servlet.http.HttpServletRequest;

@RestController
//@CrossOrigin(origins = "http://localhost:5173")
@RequestMapping("/company")
public class CompanyController {

    @Autowired
    private CompanyService companyService;

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> registerCompany(
            @RequestBody CompanyRegistrationRequest request
    ) {
        try {
            // Validate required fields
            if (request.getCompany() == null || request.getAdminEmployee() == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of(
                                "status", "error",
                                "message", "Company and admin employee details are required"
                        ));
            }

            Company company = request.getCompany();
            Employee adminEmployee = request.getAdminEmployee();

            // Create empty objects for other required service params
            Role adminRole = new Role();
            EmployeeRole employeeRole = new EmployeeRole();
            LeaveBalance leaveBalance = new LeaveBalance();
            AuditLog auditLog = new AuditLog();
            Department defaultDepartment = new Department();

            // Call service
            Map<String, Object> response = companyService.registercompany(
                    company, adminEmployee, adminRole, employeeRole, leaveBalance, auditLog, defaultDepartment
            );

            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of(
                            "status", "error",
                            "message", "Company registration failed",
                            "error", e.getMessage()
                    ));
        }
    }
    
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody LoginRequest request, HttpServletRequest httpRequest) {
        try {
            if (request.getEmail() == null || request.getPassword() == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("status", "error", "message", "Email and password are required"));
            }

            String ipAddress = httpRequest.getRemoteAddr();
            Map<String, Object> response = companyService.authenticate(request.getEmail(), 
                    request.getPassword(), request.getDeviceInfo(), ipAddress);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("status", "error", "message", "Login failed", "error", e.getMessage()));
        }
    }

    @PostMapping("/refresh")
    public ResponseEntity<Map<String, Object>> refresh(@RequestBody RefreshRequest request, HttpServletRequest httpRequest) {
        try {
            if (request.getRefreshToken() == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("status", "error", "message", "Refresh token is required"));
            }

            String ipAddress = httpRequest.getRemoteAddr();
            Map<String, Object> response = companyService.refreshAccessToken(
                    request.getRefreshToken(), request.getDeviceInfo(), ipAddress);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("status", "error", "message", "Refresh token invalid or expired", "error", e.getMessage()));
        }
    }
       
    @PostMapping("/logout")
    public ResponseEntity<Map<String, Object>> logout(@RequestBody LogoutRequest request, HttpServletRequest httpRequest) {
        try {
            if (request.getRefreshToken() == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("status", "error", "message", "Refresh token is required"));
            }

            String ipAddress = httpRequest.getRemoteAddr();
            Map<String, Object> response = companyService.logout(request.getRefreshToken(), request.getDeviceInfo(), ipAddress);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("status", "error", "message", "Logout failed", "error", e.getMessage()));
        }
    }
    

 // View company profile
    @GetMapping("/{companyId}")
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> getCompany(@PathVariable Long companyId) {
        try {
            Company company = companyService.getCompanyById(companyId);
            if (company == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("status", "error", "message", "Company not found"));
            }

            Map<String, Object> response = new HashMap<>();
            response.put("companyId", company.getCompanyId());
            response.put("companyName", company.getCompanyName());
            response.put("companyDomain", company.getCompanyDomain());
            response.put("companyIndustry", company.getCompanyindustry());
            response.put("companyLogo", company.getCompanyLogo());
            response.put("companyIsActive", company.isCompanyisActive());
            response.put("companyCreatedOn", company.getCompanycreatedOn());
            response.put("companyUpdatedOn", company.getCompanyupdatedOn());
            response.put("companyTimezone", company.getCompanytimezone());
            response.put("companyCountry", company.getCompanycountry());
            response.put("companySubscriptionPlan", company.getCompanysubscriptionPlan() != null ? company.getCompanysubscriptionPlan().toString() : null);
            response.put("status", "success");
            response.put("message", "Company retrieved successfully");

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("status", "error", "message", "Failed to retrieve company", "error", e.getMessage()));
        }
    }

    // Edit company
    @PutMapping("/{companyId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> updateCompany(
            @PathVariable Long companyId,
            @RequestPart("companyData") CompanyUpdateRequest request,
            @RequestPart(value = "companyLogo", required = false) MultipartFile companyLogoFile,
            @RequestParam Long changedByEmpId) {
        try {
            if (request == null || request.getCompanyName() == null || request.getCompanyName().isBlank()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("status", "error", "message", "Company name is required"));
            }

            Map<String, Object> response = companyService.updateCompany(
                    companyId,
                    request.getCompanyName(),
                    request.getCompanyDomain(),
                    request.getCompanyindustry(),
                    companyLogoFile,
                    request.getCompanyisActive(),
                    request.getCompanytimezone(),
                    request.getCompanycountry(),
                    request.getCompanysubscriptionPlan(),
                    changedByEmpId
            );

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("status", "error", "message", "Failed to update company", "error", e.getMessage()));
        }
    }
    
}