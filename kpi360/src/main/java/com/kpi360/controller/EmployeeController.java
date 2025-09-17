
package com.kpi360.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kpi360.model.Employee;
import com.kpi360.repository.EmployeeRepository;
import com.kpi360.service.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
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
    private EmployeeRepository employeeRepository;

    @Autowired
    private ObjectMapper objectMapper;

    /**
     * Retrieves a list of employees. Accessible by ADMIN.
     *
     * @param companyId      Optional filter by company ID.
     * @param departmentId   Optional filter by department ID.
     * @param searchKeyword  Optional keyword for searching employees.
     * @return ResponseEntity containing a map of employee data or an error message.
     */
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

    /**
     * Retrieves a specific employee by their ID. Accessible by ADMIN or the employee themselves.
     *
     * @param empId The ID of the employee to retrieve.
     * @return ResponseEntity containing the employee data or an error message.
     */
    @GetMapping("/{empId}")
    @PreAuthorize("hasRole('ADMIN') or authentication.principal == #empId.toString()")
    public ResponseEntity<Map<String, Object>> getEmployee(@PathVariable Long empId) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String principal = (String) authentication.getPrincipal();
            Optional<Employee> changedByEmployee = employeeRepository.findByEmpemail(principal);
            if (changedByEmployee.isEmpty()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("status", "error", "message", "Authenticated employee not found"));
            }
            Long changedByEmpId = changedByEmployee.get().getEmpId();

            Map<String, Object> response = employeeService.getEmployeeProfile(empId, changedByEmpId);
            if (response.containsKey("status") && "error".equals(response.get("status"))) {
                HttpStatus status = "Employee not found".equals(response.get("message")) ||
                        "Changed by employee (admin) not found".equals(response.get("message"))
                        ? HttpStatus.NOT_FOUND : HttpStatus.BAD_REQUEST;
                return ResponseEntity.status(status).body(response);
            }

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("status", "error", "message", "Failed to retrieve employee profile", "error", e.getMessage()));
        }
    }

    /**
     * Creates a new employee. Accessible only by ADMIN.
     *
     * @param employeeData The employee data as a JSON string.
     * @param empprofilePhotoFile The profile photo file (optional).
     * @param changedByEmpId The ID of the administrator performing the action.
     * @return ResponseEntity with creation status or error message.
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> createEmployee(
            @RequestPart("employeeData") String employeeData,
            @RequestPart(value = "empprofilePhoto", required = false) MultipartFile empprofilePhotoFile,
            @RequestParam Long changedByEmpId) {
        try {
            EmployeeCreateRequest request = objectMapper.readValue(employeeData, EmployeeCreateRequest.class);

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

    /**
     * Updates an existing employee. Accessible only by ADMIN.
     *
     * @param empId           The ID of the employee to update.
     * @param employeeDataString The updated employee data as a JSON string.
     * @param empprofilePhotoFile The new profile photo file (optional).
     * @param changedByEmpId  The ID of the administrator performing the action.
     * @return ResponseEntity with update status or error message.
     */
    @PutMapping("/{empId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> updateEmployee(
            @PathVariable Long empId,
            @RequestPart("employeeData") String employeeDataString,
            @RequestPart(value = "empprofilePhoto", required = false) MultipartFile empprofilePhotoFile,
            @RequestParam Long changedByEmpId) {
        try {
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

    /**
     * Deletes an employee. Accessible only by ADMIN.
     *
     * @param empId           The ID of the employee to delete.
     * @param changedByEmpId  The ID of the administrator performing the action.
     * @return ResponseEntity with deletion status or error message.
     */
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

    /**
     * Retrieves an employee's training records. Accessible by ADMIN or the employee themselves.
     *
     * @param empId The ID of the employee whose trainings are to be retrieved.
     * @return ResponseEntity containing the training data or an error message.
     */
    @GetMapping("/{empId}/trainings")
    @PreAuthorize("hasRole('ADMIN') or authentication.principal == #empId.toString()")
    public ResponseEntity<Map<String, Object>> getEmployeeTrainings(@PathVariable Long empId) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String principal = (String) authentication.getPrincipal();
            Optional<Employee> changedByEmployee = employeeRepository.findByEmpemail(principal);
            if (changedByEmployee.isEmpty()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("status", "error", "message", "Authenticated employee not found"));
            }
            Long changedByEmpId = changedByEmployee.get().getEmpId();

            Map<String, Object> response = employeeService.getEmployeeTrainings(empId, changedByEmpId);
            if (response.containsKey("status") && "error".equals(response.get("status"))) {
                HttpStatus status = "Employee not found".equals(response.get("message")) ||
                        "Changed by employee (admin) not found".equals(response.get("message"))
                        ? HttpStatus.NOT_FOUND : HttpStatus.BAD_REQUEST;
                return ResponseEntity.status(status).body(response);
            }

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("status", "error", "message", "Failed to retrieve employee trainings", "error", e.getMessage()));
        }
    }

    /**
     * Retrieves an employee's KPI assignments. Accessible by ADMIN or the employee themselves.
     *
     * @param empId The ID of the employee whose KPIs are to be retrieved.
     * @param startDate Optional start date for filtering KPIs.
     * @param endDate Optional end date for filtering KPIs.
     * @return ResponseEntity containing the KPI data or an error message.
     */
    @GetMapping("/{empId}/kpis")
    @PreAuthorize("hasRole('ADMIN') or authentication.principal == #empId.toString()")
    public ResponseEntity<Map<String, Object>> getEmployeeKpis(
            @PathVariable Long empId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String principal = (String) authentication.getPrincipal();
            Optional<Employee> changedByEmployee = employeeRepository.findByEmpemail(principal);
            if (changedByEmployee.isEmpty()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("status", "error", "message", "Authenticated employee not found"));
            }
            Long changedByEmpId = changedByEmployee.get().getEmpId();

            Map<String, Object> response = employeeService.getEmployeeKpis(empId, changedByEmpId, startDate, endDate);
            if (response.containsKey("status") && "error".equals(response.get("status"))) {
                HttpStatus status = "Employee not found".equals(response.get("message")) ||
                        "Changed by employee (admin) not found".equals(response.get("message"))
                        ? HttpStatus.NOT_FOUND : HttpStatus.BAD_REQUEST;
                return ResponseEntity.status(status).body(response);
            }

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("status", "error", "message", "Failed to retrieve employee KPIs", "error", e.getMessage()));
        }
    }

    /**
     * Retrieves an employee's leave balances. Accessible by ADMIN or the employee themselves.
     *
     * @param empId The ID of the employee whose leave balances are to be retrieved.
     * @param year Optional year for filtering leave balances.
     * @return ResponseEntity containing the leave balance data or an error message.
     */
    @GetMapping("/{empId}/leave-balances")
    @PreAuthorize("hasRole('ADMIN') or authentication.principal == #empId.toString()")
    public ResponseEntity<Map<String, Object>> getEmployeeLeaveBalances(
            @PathVariable Long empId,
            @RequestParam(required = false) Integer year) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String principal = (String) authentication.getPrincipal();
            Optional<Employee> changedByEmployee = employeeRepository.findByEmpemail(principal);
            if (changedByEmployee.isEmpty()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("status", "error", "message", "Authenticated employee not found"));
            }
            Long changedByEmpId = changedByEmployee.get().getEmpId();

            Map<String, Object> response = employeeService.getEmployeeLeaveBalances(empId, changedByEmpId, year);
            if (response.containsKey("status") && "error".equals(response.get("status"))) {
                HttpStatus status = "Employee not found".equals(response.get("message")) ||
                        "Changed by employee (admin) not found".equals(response.get("message"))
                        ? HttpStatus.NOT_FOUND : HttpStatus.BAD_REQUEST;
                return ResponseEntity.status(status).body(response);
            }

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("status", "error", "message", "Failed to retrieve employee leave balances", "error", e.getMessage()));
        }
    }

    /**
     * Retrieves an employee's leave requests. Accessible by ADMIN or the employee themselves.
     *
     * @param empId The ID of the employee whose leave requests are to be retrieved.
     * @param startDate Optional start date for filtering leave requests.
     * @param endDate Optional end date for filtering leave requests.
     * @return ResponseEntity containing the leave request data or an error message.
     */
    @GetMapping("/{empId}/leave-requests")
    @PreAuthorize("hasRole('ADMIN') or authentication.principal == #empId.toString()")
    public ResponseEntity<Map<String, Object>> getEmployeeLeaveRequests(
            @PathVariable Long empId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String principal = (String) authentication.getPrincipal();
            Optional<Employee> changedByEmployee = employeeRepository.findByEmpemail(principal);
            if (changedByEmployee.isEmpty()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("status", "error", "message", "Authenticated employee not found"));
            }
            Long changedByEmpId = changedByEmployee.get().getEmpId();

            Map<String, Object> response = employeeService.getEmployeeLeaveRequests(empId, changedByEmpId, startDate, endDate);
            if (response.containsKey("status") && "error".equals(response.get("status"))) {
                HttpStatus status = "Employee not found".equals(response.get("message")) ||
                        "Changed by employee (admin) not found".equals(response.get("message"))
                        ? HttpStatus.NOT_FOUND : HttpStatus.BAD_REQUEST;
                return ResponseEntity.status(status).body(response);
            }

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("status", "error", "message", "Failed to retrieve employee leave requests", "error", e.getMessage()));
        }
    }
    // --- DTOs for Request Bodies ---

    public static class EmployeeCreateRequest {
        private Long empcompanyId;
        private Long empdepartmentId;
        private String empName;
        private String empdesignation;
        private String empemail;
        private String empphone;
        private String emppasswordHash;
        private Employee.EmployeeType empType;
        private String emplocale;

        // Getters and Setters
        public Long getEmpcompanyId() { return empcompanyId; }
        public void setEmpcompanyId(Long empcompanyId) { this.empcompanyId = empcompanyId; }
        public Long getEmpdepartmentId() { return empdepartmentId; }
        public void setEmpdepartmentId(Long empdepartmentId) { this.empdepartmentId = empdepartmentId; }
        public String getEmpName() { return empName; }
        public void setEmpName(String empName) { this.empName = empName; }
        public String getEmpdesignation() { return empdesignation; }
        public void setEmpdesignation(String empdesignation) { this.empdesignation = empdesignation; }
        public String getEmpemail() { return empemail; }
        public void setEmpemail(String empemail) { this.empemail = empemail; }
        public String getEmpphone() { return empphone; }
        public void setEmpphone(String empphone) { this.empphone = empphone; }
        public String getEmppasswordHash() { return emppasswordHash; }
        public void setEmppasswordHash(String emppasswordHash) { this.emppasswordHash = emppasswordHash; }
        public Employee.EmployeeType getEmpType() { return empType; }
        public void setEmpType(Employee.EmployeeType empType) { this.empType = empType; }
        public String getEmplocale() { return emplocale; }
        public void setEmplocale(String emplocale) { this.emplocale = emplocale; }
    }

    public static class EmployeeUpdateRequest {
        private Long empdepartmentId;
        private String empName;
        private String empdesignation;
        private String empphone;
        private String emppasswordHash;
        private Employee.EmployeeType empType;
        private String emplocale;
        private boolean empisActive;

        // Getters and Setters
        public Long getEmpdepartmentId() { return empdepartmentId; }
        public void setEmpdepartmentId(Long empdepartmentId) { this.empdepartmentId = empdepartmentId; }
        public String getEmpName() { return empName; }
        public void setEmpName(String empName) { this.empName = empName; }
        public String getEmpdesignation() { return empdesignation; }
        public void setEmpdesignation(String empdesignation) { this.empdesignation = empdesignation; }
        public String getEmpphone() { return empphone; }
        public void setEmpphone(String empphone) { this.empphone = empphone; }
        public String getEmppasswordHash() { return emppasswordHash; }
        public void setEmppasswordHash(String emppasswordHash) { this.emppasswordHash = emppasswordHash; }
        public Employee.EmployeeType getEmpType() { return empType; }
        public void setEmpType(Employee.EmployeeType empType) { this.empType = empType; }
        public String getEmplocale() { return emplocale; }
        public void setEmplocale(String emplocale) { this.emplocale = emplocale; }
        public boolean isEmpisActive() { return empisActive; }
        public void setEmpisActive(boolean empisActive) { this.empisActive = empisActive; }
    }
}
//package com.kpi360.controller;
//
//import com.fasterxml.jackson.databind.ObjectMapper;
//import com.kpi360.model.Employee;
//import com.kpi360.service.EmployeeService;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.security.access.prepost.PreAuthorize;
//import org.springframework.web.bind.annotation.*;
//import org.springframework.web.multipart.MultipartFile;
//
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//import java.util.stream.Collectors;
//
//@RestController
//@RequestMapping("/employee")
//public class EmployeeController {
//
//    @Autowired
//    private EmployeeService employeeService;
//
//    @Autowired
//    private ObjectMapper objectMapper;
//
//    /**
//     * Retrieves a list of employees. Accessible by ADMIN.
//     *
//     * @param companyId      Optional filter by company ID.
//     * @param departmentId   Optional filter by department ID.
//     * @param searchKeyword  Optional keyword for searching employees.
//     * @return ResponseEntity containing a map of employee data or an error message.
//     */
//    @GetMapping
//    @PreAuthorize("hasRole('ADMIN')")
//    public ResponseEntity<Map<String, Object>> listEmployees(
//            @RequestParam(required = false) Long companyId,
//            @RequestParam(required = false) Long departmentId,
//            @RequestParam(required = false) String searchKeyword) {
//        try {
//            List<Employee> employees = employeeService.listEmployees(companyId, departmentId, searchKeyword);
//            List<Map<String, Object>> employeeList = employees.stream().map(employee -> {
//                Map<String, Object> empMap = new HashMap<>();
//                empMap.put("empId", employee.getEmpId());
//                empMap.put("empName", employee.getEmpName());
//                empMap.put("empdesignation", employee.getEmpdesignation());
//                empMap.put("empemail", employee.getEmpemail());
//                empMap.put("empphone", employee.getEmpphone());
//                empMap.put("empdateJoined", employee.getEmpdateJoined());
//                empMap.put("empprofilePhoto", employee.getEmpprofilePhoto());
//                empMap.put("emplastLogin", employee.getEmplastLogin());
//                empMap.put("empisOnline", employee.isEmpisOnline());
//                empMap.put("empisActive", employee.isEmpisActive());
//                empMap.put("empcreatedOn", employee.getEmpcreatedOn());
//                empMap.put("empupdatedOn", employee.getEmpupdatedOn());
//                empMap.put("empType", employee.getEmpType());
//                empMap.put("emplocale", employee.getEmplocale());
//                empMap.put("empcompanyId", employee.getEmpcompany() != null ? employee.getEmpcompany().getCompanyId() : null);
//                empMap.put("empdepartmentId", employee.getEmpdepartment() != null ? employee.getEmpdepartment().getDeptId() : null);
//                return empMap;
//            }).collect(Collectors.toList());
//
//            Map<String, Object> response = new HashMap<>();
//            response.put("employees", employeeList);
//            response.put("status", "success");
//            response.put("message", "Employees retrieved successfully");
//            return ResponseEntity.ok(response);
//        } catch (Exception e) {
//            e.printStackTrace();
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
//                    .body(Map.of("status", "error", "message", "Failed to retrieve employees", "error", e.getMessage()));
//        }
//    }
//
//    /**
//     * Retrieves a specific employee by their ID. Accessible by ADMIN.
//     *
//     * @param empId The ID of the employee to retrieve.
//     * @return ResponseEntity containing the employee data or an error message.
//     */
//    @GetMapping("/{empId}")
//    @PreAuthorize("hasRole('ADMIN')")
//    public ResponseEntity<Map<String, Object>> getEmployee(@PathVariable Long empId) {
//        try {
//            Employee employee = employeeService.getEmployeeById(empId);
//            if (employee == null) {
//                return ResponseEntity.status(HttpStatus.NOT_FOUND)
//                        .body(Map.of("status", "error", "message", "Employee not found"));
//            }
//
//            Map<String, Object> empMap = new HashMap<>();
//            empMap.put("empId", employee.getEmpId());
//            empMap.put("empName", employee.getEmpName());
//            empMap.put("empdesignation", employee.getEmpdesignation());
//            empMap.put("empemail", employee.getEmpemail());
//            empMap.put("empphone", employee.getEmpphone());
//            empMap.put("empdateJoined", employee.getEmpdateJoined());
//            empMap.put("empprofilePhoto", employee.getEmpprofilePhoto());
//            empMap.put("emplastLogin", employee.getEmplastLogin());
//            empMap.put("empisOnline", employee.isEmpisOnline());
//            empMap.put("empisActive", employee.isEmpisActive());
//            empMap.put("empcreatedOn", employee.getEmpcreatedOn());
//            empMap.put("empupdatedOn", employee.getEmpupdatedOn());
//            empMap.put("empType", employee.getEmpType());
//            empMap.put("emplocale", employee.getEmplocale());
//            empMap.put("empcompanyId", employee.getEmpcompany() != null ? employee.getEmpcompany().getCompanyId() : null);
//            empMap.put("empdepartmentId", employee.getEmpdepartment() != null ? employee.getEmpdepartment().getDeptId() : null);
//            empMap.put("status", "success");
//            empMap.put("message", "Employee retrieved successfully");
//
//            return ResponseEntity.ok(empMap);
//        } catch (Exception e) {
//            e.printStackTrace();
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
//                    .body(Map.of("status", "error", "message", "Failed to retrieve employee", "error", e.getMessage()));
//        }
//    }
//
//    /**
//     * Creates a new employee. Accessible only by ADMIN.
//     *
//     * @param employeeData The employee data as a JSON string.
//     * @param empprofilePhotoFile The profile photo file (optional).
//     * @param changedByEmpId The ID of the administrator performing the action.
//     * @return ResponseEntity with creation status or error message.
//     */
//    @PostMapping
//    @PreAuthorize("hasRole('ADMIN')")
//    public ResponseEntity<Map<String, Object>> createEmployee(
//            @RequestPart("employeeData") String employeeData,
//            @RequestPart(value = "empprofilePhoto", required = false) MultipartFile empprofilePhotoFile,
//            @RequestParam Long changedByEmpId) {
//        try {
//            // Parse the JSON string to EmployeeCreateRequest
//            EmployeeCreateRequest request = objectMapper.readValue(employeeData, EmployeeCreateRequest.class);
//
//            // Validate required fields
//            if (request == null || request.getEmpemail() == null || request.getEmpemail().isBlank()) {
//                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
//                        .body(Map.of("status", "error", "message", "Employee email is required"));
//            }
//            if (request.getEmpcompanyId() == null) {
//                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
//                        .body(Map.of("status", "error", "message", "Company ID is required"));
//            }
//            if (request.getEmpName() == null || request.getEmpName().isBlank()) {
//                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
//                        .body(Map.of("status", "error", "message", "Employee name is required"));
//            }
//
//            // Call service to create employee
//            Map<String, Object> response = employeeService.createEmployee(
//                    request.getEmpcompanyId(),
//                    request.getEmpdepartmentId(),
//                    request.getEmpName(),
//                    request.getEmpdesignation(),
//                    request.getEmpemail(),
//                    request.getEmpphone(),
//                    empprofilePhotoFile,
//                    request.getEmppasswordHash(),
//                    request.getEmpType(),
//                    request.getEmplocale(),
//                    changedByEmpId
//            );
//
//            // Handle service errors
//            if (response.containsKey("status") && "error".equals(response.get("status"))) {
//                HttpStatus status = HttpStatus.BAD_REQUEST;
//                if ("Company not found".equals(response.get("message")) ||
//                    "Department not found".equals(response.get("message")) ||
//                    "Changed by employee not found".equals(response.get("message")) ||
//                    "Email already exists".equals(response.get("message"))) {
//                    status = HttpStatus.NOT_FOUND;
//                }
//                return ResponseEntity.status(status).body(response);
//            }
//
//            return ResponseEntity.status(HttpStatus.CREATED).body(response);
//        } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
//            e.printStackTrace();
//            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
//                    .body(Map.of("status", "error", "message", "Invalid JSON format for employee data", "error", e.getMessage()));
//        } catch (Exception e) {
//            e.printStackTrace();
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
//                    .body(Map.of("status", "error", "message", "Failed to create employee", "error", e.getMessage()));
//        }
//    }
//
//    /**
//     * Updates an existing employee. Accessible only by ADMIN.
//     *
//     * @param empId           The ID of the employee to update.
//     * @param employeeDataString The updated employee data as a JSON string.
//     * @param empprofilePhotoFile The new profile photo file (optional).
//     * @param changedByEmpId  The ID of the administrator performing the action.
//     * @return ResponseEntity with update status or error message.
//     */
//    @PutMapping("/{empId}")
//    @PreAuthorize("hasRole('ADMIN')")
//    public ResponseEntity<Map<String, Object>> updateEmployee(
//            @PathVariable Long empId,
//            @RequestPart("employeeData") String employeeDataString,
//            @RequestPart(value = "empprofilePhoto", required = false) MultipartFile empprofilePhotoFile,
//            @RequestParam Long changedByEmpId) {
//        try {
//            // Manually parse the JSON string to your DTO
//            EmployeeUpdateRequest request = objectMapper.readValue(employeeDataString, EmployeeUpdateRequest.class);
//            
//            if (request == null || request.getEmpName() == null || request.getEmpName().isBlank()) {
//                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
//                        .body(Map.of("status", "error", "message", "Employee name is required"));
//            }
//
//            Map<String, Object> response = employeeService.updateEmployee(
//                    empId,
//                    request.getEmpdepartmentId(),
//                    request.getEmpName(),
//                    request.getEmpdesignation(),
//                    request.getEmpphone(),
//                    empprofilePhotoFile,
//                    request.getEmppasswordHash(),
//                    request.getEmpType(),
//                    request.getEmplocale(),
//                    request.isEmpisActive(),
//                    changedByEmpId
//            );
//
//            if (response.containsKey("status") && "error".equals(response.get("status"))) {
//                HttpStatus status = HttpStatus.BAD_REQUEST;
//                if ("Employee not found".equals(response.get("message")) || 
//                    "Department not found".equals(response.get("message")) || 
//                    "Changed by employee not found".equals(response.get("message"))) {
//                    status = HttpStatus.NOT_FOUND;
//                }
//                return ResponseEntity.status(status).body(response);
//            }
//
//            return ResponseEntity.ok(response);
//        } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
//            e.printStackTrace();
//            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
//                    .body(Map.of("status", "error", "message", "Invalid JSON format for employee data", "error", e.getMessage()));
//        } catch (Exception e) {
//            e.printStackTrace();
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
//                    .body(Map.of("status", "error", "message", "Failed to update employee", "error", e.getMessage()));
//        }
//    }
//
//    /**
//     * Deletes an employee. Accessible only by ADMIN.
//     *
//     * @param empId           The ID of the employee to delete.
//     * @param changedByEmpId  The ID of the administrator performing the action.
//     * @return ResponseEntity with deletion status or error message.
//     */
//    @DeleteMapping("/{empId}")
//    @PreAuthorize("hasRole('ADMIN')")
//    public ResponseEntity<Map<String, Object>> deleteEmployee(
//            @PathVariable Long empId,
//            @RequestParam Long changedByEmpId) {
//        try {
//            Map<String, Object> response = employeeService.deleteEmployee(empId, changedByEmpId);
//
//            if (response.containsKey("status") && "error".equals(response.get("status"))) {
//                HttpStatus status = HttpStatus.BAD_REQUEST;
//                if ("Employee not found".equals(response.get("message")) || 
//                    "Changed by employee not found".equals(response.get("message"))) {
//                    status = HttpStatus.NOT_FOUND;
//                }
//                return ResponseEntity.status(status).body(response);
//            }
//
//            return ResponseEntity.ok(response);
//        } catch (Exception e) {
//            e.printStackTrace();
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
//                    .body(Map.of("status", "error", "message", "Failed to delete employee", "error", e.getMessage()));
//        }
//    }
//
//    // --- DTOs for Request Bodies ---
//
//    public static class EmployeeCreateRequest {
//        private Long empcompanyId;
//        private Long empdepartmentId;
//        private String empName;
//        private String empdesignation;
//        private String empemail;
//        private String empphone;
//        private String emppasswordHash;
//        private Employee.EmployeeType empType;
//        private String emplocale;
//
//        // Getters and Setters
//        public Long getEmpcompanyId() { return empcompanyId; }
//        public void setEmpcompanyId(Long empcompanyId) { this.empcompanyId = empcompanyId; }
//        public Long getEmpdepartmentId() { return empdepartmentId; }
//        public void setEmpdepartmentId(Long empdepartmentId) { this.empdepartmentId = empdepartmentId; }
//        public String getEmpName() { return empName; }
//        public void setEmpName(String empName) { this.empName = empName; }
//        public String getEmpdesignation() { return empdesignation; }
//        public void setEmpdesignation(String empdesignation) { this.empdesignation = empdesignation; }
//        public String getEmpemail() { return empemail; }
//        public void setEmpemail(String empemail) { this.empemail = empemail; }
//        public String getEmpphone() { return empphone; }
//        public void setEmpphone(String empphone) { this.empphone = empphone; }
//        public String getEmppasswordHash() { return emppasswordHash; }
//        public void setEmppasswordHash(String emppasswordHash) { this.emppasswordHash = emppasswordHash; }
//        public Employee.EmployeeType getEmpType() { return empType; }
//        public void setEmpType(Employee.EmployeeType empType) { this.empType = empType; }
//        public String getEmplocale() { return emplocale; }
//        public void setEmplocale(String emplocale) { this.emplocale = emplocale; }
//    }
//
//    public static class EmployeeUpdateRequest {
//        private Long empdepartmentId;
//        private String empName;
//        private String empdesignation;
//        private String empphone;
//        private String emppasswordHash;
//        private Employee.EmployeeType empType;
//        private String emplocale;
//        private boolean empisActive;
//
//        // Getters and Setters
//        public Long getEmpdepartmentId() { return empdepartmentId; }
//        public void setEmpdepartmentId(Long empdepartmentId) { this.empdepartmentId = empdepartmentId; }
//        public String getEmpName() { return empName; }
//        public void setEmpName(String empName) { this.empName = empName; }
//        public String getEmpdesignation() { return empdesignation; }
//        public void setEmpdesignation(String empdesignation) { this.empdesignation = empdesignation; }
//        public String getEmpphone() { return empphone; }
//        public void setEmpphone(String empphone) { this.empphone = empphone; }
//        public String getEmppasswordHash() { return emppasswordHash; }
//        public void setEmppasswordHash(String emppasswordHash) { this.emppasswordHash = emppasswordHash; }
//        public Employee.EmployeeType getEmpType() { return empType; }
//        public void setEmpType(Employee.EmployeeType empType) { this.empType = empType; }
//        public String getEmplocale() { return emplocale; }
//        public void setEmplocale(String emplocale) { this.emplocale = emplocale; }
//        public boolean isEmpisActive() { return empisActive; }
//        public void setEmpisActive(boolean empisActive) { this.empisActive = empisActive; }
//    }
//}