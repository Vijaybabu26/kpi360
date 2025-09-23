package com.kpi360.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kpi360.model.*;
import com.kpi360.dto.*;
import com.kpi360.service.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/employee")
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;

    @Autowired
    private ObjectMapper objectMapper;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> listEmployees(
            @RequestParam(required = false) Long companyId,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) String searchKeyword) {
        try {
            List<Employee> employees = employeeService.listEmployees(companyId, departmentId, searchKeyword);
            List<Map<String, Object>> employeeList = employees.stream().map(employee -> {
                Map<String, Object> empMap = new HashMap<>();
                empMap.put("empId", employee.getEmpId());
                empMap.put("empName", employee.getEmpName());
                empMap.put("empdesignation", employee.getEmpdesignation());
                empMap.put("empemail", employee.getEmpemail());
                empMap.put("empphone", employee.getEmpphone());
                empMap.put("empdateJoined", employee.getEmpdateJoined());
                empMap.put("empprofilePhoto", employee.getEmpprofilePhoto());
                empMap.put("emplastLogin", employee.getEmplastLogin());
                empMap.put("empisOnline", employee.isEmpisOnline());
                empMap.put("empisActive", employee.isEmpisActive());
                empMap.put("empcreatedOn", employee.getEmpcreatedOn());
                empMap.put("empupdatedOn", employee.getEmpupdatedOn());
                empMap.put("empType", employee.getEmpType());
                empMap.put("emplocale", employee.getEmplocale());
                empMap.put("empcompanyId", employee.getEmpcompany() != null ? employee.getEmpcompany().getCompanyId() : null);
                empMap.put("empdepartmentId", employee.getEmpdepartment() != null ? employee.getEmpdepartment().getDeptId() : null);
                return empMap;
            }).collect(Collectors.toList());

            Map<String, Object> response = new HashMap<>();
            response.put("employees", employeeList);
            response.put("status", "success");
            response.put("message", "Employees retrieved successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("status", "error", "message", "Failed to retrieve employees", "error", e.getMessage()));
        }
    }

    @GetMapping("/{empId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getEmployee(@PathVariable Long empId) {
        try {
            Employee employee = employeeService.getEmployeeById(empId);
            if (employee == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("status", "error", "message", "Employee not found"));
            }

            Map<String, Object> empMap = new HashMap<>();
            empMap.put("empId", employee.getEmpId());
            empMap.put("empName", employee.getEmpName());
            empMap.put("empdesignation", employee.getEmpdesignation());
            empMap.put("empemail", employee.getEmpemail());
            empMap.put("empphone", employee.getEmpphone());
            empMap.put("empdateJoined", employee.getEmpdateJoined());
            empMap.put("empprofilePhoto", employee.getEmpprofilePhoto());
            empMap.put("emplastLogin", employee.getEmplastLogin());
            empMap.put("empisOnline", employee.isEmpisOnline());
            empMap.put("empisActive", employee.isEmpisActive());
            empMap.put("empcreatedOn", employee.getEmpcreatedOn());
            empMap.put("empupdatedOn", employee.getEmpupdatedOn());
            empMap.put("empType", employee.getEmpType());
            empMap.put("emplocale", employee.getEmplocale());
            empMap.put("empcompanyId", employee.getEmpcompany() != null ? employee.getEmpcompany().getCompanyId() : null);
            empMap.put("empdepartmentId", employee.getEmpdepartment() != null ? employee.getEmpdepartment().getDeptId() : null);
            empMap.put("status", "success");
            empMap.put("message", "Employee retrieved successfully");

            return ResponseEntity.ok(empMap);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("status", "error", "message", "Failed to retrieve employee", "error", e.getMessage()));
        }
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> createEmployee(
            @RequestPart("employeeData") String employeeData,
            @RequestPart(value = "empprofilePhoto", required = false) MultipartFile empprofilePhotoFile,
            @RequestParam Long changedByEmpId) {
        try {
            // Parse the JSON string to EmployeeCreateRequest
            EmployeeCreateRequest request = objectMapper.readValue(employeeData, EmployeeCreateRequest.class);

            // Validate required fields
            if (request == null || request.getEmpemail() == null || request.getEmpemail().isBlank()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("status", "error", "message", "Employee email is required"));
            }
            if (request.getEmpcompanyId() == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("status", "error", "message", "Company ID is required"));
            }
            if (request.getEmpName() == null || request.getEmpName().isBlank()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("status", "error", "message", "Employee name is required"));
            }

            // Call service to create employee
            Map<String, Object> response = employeeService.createEmployee(
                    request.getEmpcompanyId(),
                    request.getEmpdepartmentId(),
                    request.getEmpName(),
                    request.getEmpdesignation(),
                    request.getEmpemail(),
                    request.getEmpphone(),
                    empprofilePhotoFile,
                    request.getEmppasswordHash(),
                    request.getEmpType(),
                    request.getEmplocale(),
                    changedByEmpId
            );

            // Handle service errors
            if (response.containsKey("status") && "error".equals(response.get("status"))) {
                HttpStatus status = HttpStatus.BAD_REQUEST;
                if ("Company not found".equals(response.get("message")) ||
                    "Department not found".equals(response.get("message")) ||
                    "Changed by employee not found".equals(response.get("message")) ||
                    "Email already exists".equals(response.get("message"))) {
                    status = HttpStatus.NOT_FOUND;
                }
                return ResponseEntity.status(status).body(response);
            }

            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("status", "error", "message", "Invalid JSON format for employee data", "error", e.getMessage()));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("status", "error", "message", "Failed to create employee", "error", e.getMessage()));
        }
    }

    @PutMapping("/{empId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> updateEmployee(
            @PathVariable Long empId,
            @RequestPart("employeeData") String employeeDataString,
            @RequestPart(value = "empprofilePhoto", required = false) MultipartFile empprofilePhotoFile,
            @RequestParam Long changedByEmpId) {
        try {
            // Manually parse the JSON string to your DTO
            EmployeeUpdateRequest request = objectMapper.readValue(employeeDataString, EmployeeUpdateRequest.class);
            
            if (request == null || request.getEmpName() == null || request.getEmpName().isBlank()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("status", "error", "message", "Employee name is required"));
            }

            Map<String, Object> response = employeeService.updateEmployee(
                    empId,
                    request.getEmpdepartmentId(),
                    request.getEmpName(),
                    request.getEmpdesignation(),
                    request.getEmpphone(),
                    empprofilePhotoFile,
                    request.getEmppasswordHash(),
                    request.getEmpType(),
                    request.getEmplocale(),
                    request.isEmpisActive(),
                    changedByEmpId
            );

            if (response.containsKey("status") && "error".equals(response.get("status"))) {
                HttpStatus status = HttpStatus.BAD_REQUEST;
                if ("Employee not found".equals(response.get("message")) || 
                    "Department not found".equals(response.get("message")) || 
                    "Changed by employee not found".equals(response.get("message"))) {
                    status = HttpStatus.NOT_FOUND;
                }
                return ResponseEntity.status(status).body(response);
            }

            return ResponseEntity.ok(response);
        } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("status", "error", "message", "Invalid JSON format for employee data", "error", e.getMessage()));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("status", "error", "message", "Failed to update employee", "error", e.getMessage()));
        }
    }

    @DeleteMapping("/{empId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> deleteEmployee(
            @PathVariable Long empId,
            @RequestParam Long changedByEmpId) {
        try {
            Map<String, Object> response = employeeService.deleteEmployee(empId, changedByEmpId);

            if (response.containsKey("status") && "error".equals(response.get("status"))) {
                HttpStatus status = HttpStatus.BAD_REQUEST;
                if ("Employee not found".equals(response.get("message")) || 
                    "Changed by employee not found".equals(response.get("message"))) {
                    status = HttpStatus.NOT_FOUND;
                }
                return ResponseEntity.status(status).body(response);
            }

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("status", "error", "message", "Failed to delete employee", "error", e.getMessage()));
        }
    }

    //kpi rest api  
   
    @GetMapping("/{empId}/kpis")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<Map<String, Object>> getAssignedKpis(@PathVariable Long empId) {
        try {
            List<EmployeeKpi> assignedKpis = employeeService.getAssignedKpisForEmployee(empId);

            // Transform to map (instead of exposing entity directly)
            List<Map<String, Object>> kpiList = assignedKpis.stream().map(kpi -> {
                Map<String, Object> kpiMap = new HashMap<>();
                kpiMap.put("empKpiId", kpi.getEmpkpiemployee().getEmpId());
                kpiMap.put("kpiId", kpi.getEmpkpi().getKpiId());
                kpiMap.put("kpiName", kpi.getEmpkpi().getKpiName());
                kpiMap.put("targetValue", kpi.getEmpkpitargetValue());
                kpiMap.put("achievedValue", kpi.getEmpkpiachievedValue());
                kpiMap.put("progressPercent", kpi.getEmpkpiprogressPercentage());
                kpiMap.put("status",kpi.getEmpkpistatus());
                kpiMap.put("periodStart",kpi.getEmpkpiperiodStart());
                kpiMap.put("periodEnd",kpi.getEmpkpiperiodEnd());
                return kpiMap;
            }).collect(Collectors.toList());

            Map<String, Object> response = new HashMap<>();
            response.put("kpis", kpiList);
            response.put("status", "success");
            response.put("message", assignedKpis.isEmpty() ? "No KPIs assigned" : "KPIs retrieved successfully");

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("status", "error", "message", "Failed to retrieve KPIs", "error", e.getMessage()));
        }
    }

    @PostMapping("/{empId}/kpis")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> assignEmployeeKpi(
            @PathVariable Long empId,
            @RequestBody KpiAssignmentRequest request,
            @RequestParam Long changedByEmpId) {
        try {
            Map<String, Object> response = employeeService.assignKpiToEmployee(empId, request.getKpiId(), request.getTargetValue(), request.getPeriodStart(), request.getPeriodEnd(), changedByEmpId);
            if (response.containsKey("status") && "error".equals(response.get("status"))) {
                HttpStatus status = "Employee not found".equals(response.get("message"))
                        || "Changed by employee (admin) not found".equals(response.get("message"))
                        || "KPI not found".equals(response.get("message"))
                        ? HttpStatus.NOT_FOUND : HttpStatus.BAD_REQUEST;
                return ResponseEntity.status(status).body(response);
            }

            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("status", "error", "message", "Failed to assign KPI", "error", e.getMessage()));
        }
    }

    @PutMapping("/{empId}/kpis/{empKpiId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> updateEmployeeKpi(
            @PathVariable Long empId,
            @PathVariable Long empKpiId,
            @RequestBody KpiUpdateRequest request,
            @RequestParam Long changedByEmpId) {
        try {
            Map<String, Object> response = employeeService.updateEmployeeKpi(empId, empKpiId, request.getTargetValue(), request.getAchievedValue(), request.getStatus(), changedByEmpId);
            if (response.containsKey("status") && "error".equals(response.get("status"))) {
                HttpStatus status = "Employee not found".equals(response.get("message"))
                        || "Changed by employee (admin) not found".equals(response.get("message"))
                        || "KPI assignment not found".equals(response.get("message"))
                        ? HttpStatus.NOT_FOUND : HttpStatus.BAD_REQUEST;
                return ResponseEntity.status(status).body(response);
            }

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("status", "error", "message", "Failed to update KPI", "error", e.getMessage()));
        }
    }

    @DeleteMapping("/{empId}/kpis/{empKpiId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> deleteEmployeeKpi(
            @PathVariable Long empId,
            @PathVariable Long empKpiId,
            @RequestParam Long changedByEmpId) {
        try {
            Map<String, Object> response = employeeService.deleteEmployeeKpi(empId, empKpiId, changedByEmpId);
            if (response.containsKey("status") && "error".equals(response.get("status"))) {
                HttpStatus status = "Employee not found".equals(response.get("message"))
                        || "Changed by employee (admin) not found".equals(response.get("message"))
                        || "KPI assignment not found".equals(response.get("message"))
                        ? HttpStatus.NOT_FOUND : HttpStatus.BAD_REQUEST;
                return ResponseEntity.status(status).body(response);
            }

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("status", "error", "message", "Failed to delete KPI", "error", e.getMessage()));
        }
    }
    
    @PostMapping("/{empId}/kpis/{empKpiId}/refresh")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<Map<String, Object>> refreshEmployeeKpi(
            @PathVariable Long empId,
            @PathVariable Long empKpiId) {
        try {
            Map<String, Object> response = employeeService.refreshEmployeeKpi(empId, empKpiId);

            if ("error".equals(response.get("status"))) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of(
                            "status", "error",
                            "message", "Failed to refresh KPI progress",
                            "error", e.getMessage()
                    ));
        }
    }
    
    //kpi rest alert apis
    
    @PostMapping("/{empId}/kpis/{empKpiId}/alert")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> triggerKpiAlert(
            @PathVariable Long empId,
            @PathVariable Long empKpiId,
            @RequestParam Long changedByEmpId) {
        try {
            Map<String, Object> response = employeeService.triggerKpiAlert(empId, empKpiId, changedByEmpId);
            if (response.containsKey("status") && "error".equals(response.get("status"))) {
                HttpStatus status = "Employee not found".equals(response.get("message"))
                        || "Changed by employee (admin) not found".equals(response.get("message"))
                        || "KPI assignment not found".equals(response.get("message"))
                        ? HttpStatus.NOT_FOUND : HttpStatus.BAD_REQUEST;
                return ResponseEntity.status(status).body(response);
            }

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("status", "error", "message", "Failed to trigger KPI alert", "error", e.getMessage()));
        }
    }
    
    @PostMapping("/kpis/{kpiId}/alert")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> configureKpiAlert(
            @PathVariable Long kpiId,
            @RequestBody Map<String, Object> requestBody) {
        try {
            Map<String, Object> response = employeeService.configureKpiAlert(kpiId, requestBody);
            if ("error".equals(response.get("status"))) {
                return ResponseEntity.badRequest().body(response);
            }
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("status", "error", "message", "Failed to configure KPI alert", "error", e.getMessage()));
        }
    }
    
    @GetMapping("/kpis/{kpiId}/alert")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<?> getKpiAlerts(@PathVariable Long kpiId) {
        try {
            List<Map<String, Object>> alerts = employeeService.getKpiAlerts(kpiId);
            return ResponseEntity.ok(alerts);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("status", "error", "message", "Failed to fetch KPI alerts", "error", e.getMessage()));
        }
    }


    
    // kpi summary api 
    

    @GetMapping("/company/{companyId}/kpis/summary")
    public ResponseEntity<?> getCompanyKpiSummary(@PathVariable Long companyId) {
        return ResponseEntity.ok(employeeService.getCompanyKpiSummary(companyId));
    }

    @GetMapping("/{empId}/kpis/summary")
    public ResponseEntity<?> getEmployeeKpiSummary(@PathVariable Long empId) {
        return ResponseEntity.ok(employeeService.getEmployeeKpiSummary(empId));
    }

    @GetMapping("/kpis/report")
    public ResponseEntity<byte[]> exportKpiReport(
            @RequestParam Long companyId,
            @RequestParam String period,
            @RequestParam(defaultValue = "pdf") String format) {

        byte[] reportBytes = employeeService.exportKpiReport(companyId, period, format);

        String fileName = "KPI_Report_" + companyId + "_" + period + "." + format.toLowerCase();
        String contentType = format.equalsIgnoreCase("excel")
                ? "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                : "application/pdf";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + fileName)
                .contentType(MediaType.parseMediaType(contentType))
                .body(reportBytes);
    }

    
    
    @GetMapping("/{empId}/roles")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getEmployeeRoles(@PathVariable Long empId) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String principal = (String) authentication.getPrincipal();
            Optional<Employee> changedByEmployee = employeeService.getEmployeeByEmail(principal);
            if (changedByEmployee.isEmpty()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("status", "error", "message", "Authenticated employee not found"));
            }
            Long changedByEmpId = changedByEmployee.get().getEmpId();

            Map<String, Object> response = employeeService.getEmployeeRoles(empId, changedByEmpId);
            if (response.containsKey("status") && "error".equals(response.get("status"))) {
                HttpStatus status = "Employee not found".equals(response.get("message"))
                        || "Changed by employee (admin) not found".equals(response.get("message"))
                        ? HttpStatus.NOT_FOUND : HttpStatus.BAD_REQUEST;
                return ResponseEntity.status(status).body(response);
            }

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("status", "error", "message", "Failed to retrieve employee roles", "error", e.getMessage()));
        }
    }

    /**
     * Assigns one or more roles to an employee.
     *
     * @param empId The ID of the employee.
     * @param request The request body containing role IDs.
     * @param changedByEmpId The ID of the administrator performing the action.
     * @return ResponseEntity with assignment status or error message.
     */
    @PostMapping("/{empId}/roles")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> assignEmployeeRoles(
            @PathVariable Long empId,
            @RequestBody RoleAssignmentRequest request,
            @RequestParam Long changedByEmpId) {
        try {
            Map<String, Object> response = employeeService.assignRolesToEmployee(empId, request.getRoleIds(), changedByEmpId);
            if (response.containsKey("status") && "error".equals(response.get("status"))) {
                HttpStatus status = "Employee not found".equals(response.get("message"))
                        || "Changed by employee (admin) not found".equals(response.get("message"))
                        || "One or more roles not found".equals(response.get("message"))
                        ? HttpStatus.NOT_FOUND : HttpStatus.BAD_REQUEST;
                return ResponseEntity.status(status).body(response);
            }

            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("status", "error", "message", "Failed to assign roles", "error", e.getMessage()));
        }
    }

    /**
     * Removes a specific role from an employee.
     *
     * @param empId The ID of the employee.
     * @param roleId The ID of the role to remove.
     * @param changedByEmpId The ID of the administrator performing the action.
     * @return ResponseEntity with removal status or error message.
     */
    @DeleteMapping("/{empId}/roles/{roleId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> removeEmployeeRole(
            @PathVariable Long empId,
            @PathVariable Long roleId,
            @RequestParam Long changedByEmpId) {
        try {
            Map<String, Object> response = employeeService.removeRoleFromEmployee(empId, roleId, changedByEmpId);
            if (response.containsKey("status") && "error".equals(response.get("status"))) {
                HttpStatus status = "Employee not found".equals(response.get("message"))
                        || "Changed by employee (admin) not found".equals(response.get("message"))
                        || "Role assignment not found for this employee".equals(response.get("message"))
                        ? HttpStatus.NOT_FOUND : HttpStatus.BAD_REQUEST;
                return ResponseEntity.status(status).body(response);
            }

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("status", "error", "message", "Failed to remove role", "error", e.getMessage()));
        }
    }

    /**
     * Retrieves an employee's skills. Accessible by ADMIN or the employee themselves.
     *
     * @param empId The ID of the employee.
     * @return ResponseEntity containing the skills data or an error message.
     */
    @GetMapping("/{empId}/skills")
    @PreAuthorize("hasRole('ADMIN') or authentication.principal == #empId.toString()")
    public ResponseEntity<Map<String, Object>> getEmployeeSkills(@PathVariable Long empId) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String principal = (String) authentication.getPrincipal();
            Optional<Employee> changedByEmployee = employeeService.getEmployeeByEmail(principal);
            if (changedByEmployee.isEmpty()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("status", "error", "message", "Authenticated employee not found"));
            }
            Long changedByEmpId = changedByEmployee.get().getEmpId();

            Map<String, Object> response = employeeService.getEmployeeSkills(empId, changedByEmpId);
            if (response.containsKey("status") && "error".equals(response.get("status"))) {
                HttpStatus status = "Employee not found".equals(response.get("message"))
                        || "Changed by employee (admin) not found".equals(response.get("message"))
                        ? HttpStatus.NOT_FOUND : HttpStatus.BAD_REQUEST;
                return ResponseEntity.status(status).body(response);
            }

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("status", "error", "message", "Failed to retrieve employee skills", "error", e.getMessage()));
        }
    }

    /**
     * Assigns a skill to an employee.
     *
     * @param empId The ID of the employee.
     * @param request The request body containing skill ID and proficiency.
     * @param changedByEmpId The ID of the administrator performing the action.
     * @return ResponseEntity with assignment status or error message.
     */
    @PostMapping("/{empId}/skills")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> assignEmployeeSkill(
            @PathVariable Long empId,
            @RequestBody SkillAssignmentRequest request,
            @RequestParam Long changedByEmpId) {
        try {
            Map<String, Object> response = employeeService.assignSkillToEmployee(empId, request.getSkillId(), request.getProficiency(), request.isCertified(), changedByEmpId);
            if (response.containsKey("status") && "error".equals(response.get("status"))) {
                HttpStatus status = "Employee not found".equals(response.get("message"))
                        || "Changed by employee (admin) not found".equals(response.get("message"))
                        || "Skill not found".equals(response.get("message"))
                        ? HttpStatus.NOT_FOUND : HttpStatus.BAD_REQUEST;
                return ResponseEntity.status(status).body(response);
            }

            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("status", "error", "message", "Failed to assign skill", "error", e.getMessage()));
        }
    }

    /**
     * Updates an employee's skill proficiency or certification status.
     *
     * @param empId The ID of the employee.
     * @param skillId The ID of the skill to update.
     * @param request The request body containing updated proficiency and certification status.
     * @param changedByEmpId The ID of the administrator performing the action.
     * @return ResponseEntity with update status or error message.
     */
    @PutMapping("/{empId}/skills/{skillId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> updateEmployeeSkill(
            @PathVariable Long empId,
            @PathVariable Long skillId,
            @RequestBody SkillAssignmentRequest request,
            @RequestParam Long changedByEmpId) {
        try {
            Map<String, Object> response = employeeService.updateEmployeeSkill(empId, skillId, request.getProficiency(), request.isCertified(), changedByEmpId);
            if (response.containsKey("status") && "error".equals(response.get("status"))) {
                HttpStatus status = "Employee not found".equals(response.get("message"))
                        || "Changed by employee (admin) not found".equals(response.get("message"))
                        || "Skill assignment not found".equals(response.get("message"))
                        ? HttpStatus.NOT_FOUND : HttpStatus.BAD_REQUEST;
                return ResponseEntity.status(status).body(response);
            }

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("status", "error", "message", "Failed to update skill", "error", e.getMessage()));
        }
    }

    /**
     * Removes a skill from an employee.
     *
     * @param empId The ID of the employee.
     * @param skillId The ID of the skill to remove.
     * @param changedByEmpId The ID of the administrator performing the action.
     * @return ResponseEntity with removal status or error message.
     */
    @DeleteMapping("/{empId}/skills/{skillId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> removeEmployeeSkill(
            @PathVariable Long empId,
            @PathVariable Long skillId,
            @RequestParam Long changedByEmpId) {
        try {
            Map<String, Object> response = employeeService.removeSkillFromEmployee(empId, skillId, changedByEmpId);
            if (response.containsKey("status") && "error".equals(response.get("status"))) {
                HttpStatus status = "Employee not found".equals(response.get("message"))
                        || "Changed by employee (admin) not found".equals(response.get("message"))
                        || "Skill assignment not found".equals(response.get("message"))
                        ? HttpStatus.NOT_FOUND : HttpStatus.BAD_REQUEST;
                return ResponseEntity.status(status).body(response);
            }

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("status", "error", "message", "Failed to remove skill", "error", e.getMessage()));
        }
    }
    
    

    

    
    /**
     * Resets MFA or authentication session for an employee.
     *
     * @param empId The ID of the employee.
     * @param changedByEmpId The ID of the administrator performing the action.
     * @return ResponseEntity with reset status or error message.
     */
    @PostMapping("/{empId}/reset-mfa")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> resetMfaSession(
            @PathVariable Long empId,
            @RequestParam Long changedByEmpId) {
        try {
            Map<String, Object> response = employeeService.resetMfaSession(empId, changedByEmpId);
            if (response.containsKey("status") && "error".equals(response.get("status"))) {
                HttpStatus status = "Employee not found".equals(response.get("message"))
                        || "Changed by employee (admin) not found".equals(response.get("message"))
                        ? HttpStatus.NOT_FOUND : HttpStatus.BAD_REQUEST;
                return ResponseEntity.status(status).body(response);
            }

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("status", "error", "message", "Failed to reset MFA session", "error", e.getMessage()));
        }
    }

    /**
     * Sends a notification to an employee.
     *
     * @param empId The ID of the employee.
     * @param request The request body containing notification details.
     * @param changedByEmpId The ID of the administrator performing the action.
     * @return ResponseEntity with notification status or error message.
     */
    @PostMapping("/{empId}/notifications")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> sendNotification(
            @PathVariable Long empId,
            @RequestBody NotificationRequest request,
            @RequestParam Long changedByEmpId) {
        try {
            Map<String, Object> response = employeeService.sendNotification(empId, request.getMessage(), request.getNotifType(), request.getPriority(), request.getExpiresOn(), request.getRelatedEntity(), request.getRelatedEntityId(), changedByEmpId);
            if (response.containsKey("status") && "error".equals(response.get("status"))) {
                HttpStatus status = "Employee not found".equals(response.get("message"))
                        || "Changed by employee (admin) not found".equals(response.get("message"))
                        ? HttpStatus.NOT_FOUND : HttpStatus.BAD_REQUEST;
                return ResponseEntity.status(status).body(response);
            }

            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("status", "error", "message", "Failed to send notification", "error", e.getMessage()));
        }
    }

    /**
     * Retrieves audit logs for an employee.
     *
     * @param empId The ID of the employee.
     * @param startDate Optional start date for filtering logs.
     * @param endDate Optional end date for filtering logs.
     * @return ResponseEntity containing the audit logs or an error message.
     */
    @GetMapping("/{empId}/audit-logs")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getAuditLogs(
            @PathVariable Long empId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String principal = (String) authentication.getPrincipal();
            Optional<Employee> changedByEmployee = employeeService.getEmployeeByEmail(principal);
            if (changedByEmployee.isEmpty()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("status", "error", "message", "Authenticated employee not found"));
            }
            Long changedByEmpId = changedByEmployee.get().getEmpId();

            Map<String, Object> response = employeeService.getAuditLogs(empId, changedByEmpId, startDate, endDate);
            if (response.containsKey("status") && "error".equals(response.get("status"))) {
                HttpStatus status = "Employee not found".equals(response.get("message"))
                        || "Changed by employee (admin) not found".equals(response.get("message"))
                        ? HttpStatus.NOT_FOUND : HttpStatus.BAD_REQUEST;
                return ResponseEntity.status(status).body(response);
            }

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("status", "error", "message", "Failed to retrieve audit logs", "error", e.getMessage()));
        }
    }

    // DTOs for Request Bodies

    public static class RoleAssignmentRequest {
        private List<Long> roleIds;

        public List<Long> getRoleIds() {
            return roleIds;
        }

        public void setRoleIds(List<Long> roleIds) {
            this.roleIds = roleIds;
        }
    }

    public static class SkillAssignmentRequest {
        private Long skillId;
        private EmployeeSkill.Proficiency proficiency;
        private boolean certified;

        public Long getSkillId() {
            return skillId;
        }

        public void setSkillId(Long skillId) {
            this.skillId = skillId;
        }

        public EmployeeSkill.Proficiency getProficiency() {
            return proficiency;
        }

        public void setProficiency(EmployeeSkill.Proficiency proficiency) {
            this.proficiency = proficiency;
        }

        public boolean isCertified() {
            return certified;
        }

        public void setCertified(boolean certified) {
            this.certified = certified;
        }
    }

    public static class KpiAssignmentRequest {
        private Long kpiId;
        private Double targetValue;
        private LocalDate periodStart;
        private LocalDate periodEnd;

        public Long getKpiId() {
            return kpiId;
        }

        public void setKpiId(Long kpiId) {
            this.kpiId = kpiId;
        }

        public Double getTargetValue() {
            return targetValue;
        }

        public void setTargetValue(Double targetValue) {
            this.targetValue = targetValue;
        }

        public LocalDate getPeriodStart() {
            return periodStart;
        }

        public void setPeriodStart(LocalDate periodStart) {
            this.periodStart = periodStart;
        }

        public LocalDate getPeriodEnd() {
            return periodEnd;
        }

        public void setPeriodEnd(LocalDate periodEnd) {
            this.periodEnd = periodEnd;
        }
    }

    public static class KpiUpdateRequest {
        private Double targetValue;
        private Double achievedValue;
        private EmployeeKpi.Status status;

        public Double getTargetValue() {
            return targetValue;
        }

        public void setTargetValue(Double targetValue) {
            this.targetValue = targetValue;
        }

        public Double getAchievedValue() {
            return achievedValue;
        }

        public void setAchievedValue(Double achievedValue) {
            this.achievedValue = achievedValue;
        }

        public EmployeeKpi.Status getStatus() {
            return status;
        }

        public void setStatus(EmployeeKpi.Status status) {
            this.status = status;
        }
    }

    

    public static class LeaveRequestApprovalRequest {
        private LeaveRequest.Status status;
        private String comments;

        public LeaveRequest.Status getStatus() {
            return status;
        }

        public void setStatus(LeaveRequest.Status status) {
            this.status = status;
        }

        public String getComments() {
            return comments;
        }

        public void setComments(String comments) {
            this.comments = comments;
        }
    }

//    public static class LeaveRequestCreateRequest {
//        private LeaveRequest.LeaveType leaveType;
//        private LocalDate startDate;
//        private LocalDate endDate;
//        private String reason;
//
//        public LeaveRequest.LeaveType getLeaveType() {
//            return leaveType;
//        }
//
//        public void setLeaveType(LeaveRequest.LeaveType leaveType) {
//            this.leaveType = leaveType;
//        }
//
//        public LocalDate getStartDate() {
//            return startDate;
//        }
//
//        public void setStartDate(LocalDate startDate) {
//            this.startDate = startDate;
//        }
//
//        public LocalDate getEndDate() {
//            return endDate;
//        }
//
//        public void setEndDate(LocalDate endDate) {
//            this.endDate = endDate;
//        }
//
//        public String getReason() {
//            return reason;
//        }
//
//        public void setReason(String reason) {
//            this.reason = reason;
//        }
//    }

    public static class TrainingAssignmentRequest {
        private String courseName;
        private String provider;
        private LocalDate completionDate;
        private String feedback;
        private Double score;

        public String getCourseName() {
            return courseName;
        }

        public void setCourseName(String courseName) {
            this.courseName = courseName;
        }

        public String getProvider() {
            return provider;
        }

        public void setProvider(String provider) {
            this.provider = provider;
        }

        public LocalDate getCompletionDate() {
            return completionDate;
        }

        public void setCompletionDate(LocalDate completionDate) {
            this.completionDate = completionDate;
        }

        public String getFeedback() {
            return feedback;
        }

        public void setFeedback(String feedback) {
            this.feedback = feedback;
        }

        public Double getScore() {
            return score;
        }

        public void setScore(Double score) {
            this.score = score;
        }
    }

    public static class TrainingUpdateRequest {
        private boolean verified;
        private String feedback;
        private Double score;

        public boolean isVerified() {
            return verified;
        }

        public void setVerified(boolean verified) {
            this.verified = verified;
        }

        public String getFeedback() {
            return feedback;
        }

        public void setFeedback(String feedback) {
            this.feedback = feedback;
        }

        public Double getScore() {
            return score;
        }

        public void setScore(Double score) {
            this.score = score;
        }
    }

    public static class NotificationRequest {
        private String message;
        private Notification.NotifType notifType;
        private Notification.Priority priority;
        private LocalDateTime expiresOn;
        private String relatedEntity;
        private Long relatedEntityId;

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }

        public Notification.NotifType getNotifType() {
            return notifType;
        }

        public void setNotifType(Notification.NotifType notifType) {
            this.notifType = notifType;
        }

        public Notification.Priority getPriority() {
            return priority;
        }

        public void setPriority(Notification.Priority priority) {
            this.priority = priority;
        }

        public LocalDateTime getExpiresOn() {
            return expiresOn;
        }

        public void setExpiresOn(LocalDateTime expiresOn) {
            this.expiresOn = expiresOn;
        }

        public String getRelatedEntity() {
            return relatedEntity;
        }

        public void setRelatedEntity(String relatedEntity) {
            this.relatedEntity = relatedEntity;
        }

        public Long getRelatedEntityId() {
            return relatedEntityId;
        }

        public void setRelatedEntityId(Long relatedEntityId) {
            this.relatedEntityId = relatedEntityId;
        }
    }
}