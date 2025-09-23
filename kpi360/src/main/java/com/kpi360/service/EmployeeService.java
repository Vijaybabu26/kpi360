package com.kpi360.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kpi360.config.SecurityConfig;
import com.kpi360.model.*;
import com.kpi360.dto.*;
import com.kpi360.model.EmployeeSkill.EmployeeSkillId;
import com.kpi360.repository.*;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.tomcat.util.http.fileupload.ByteArrayOutputStream;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;


import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class EmployeeService {

    @Autowired
    private EmployeeRepository emprepo;

    @Autowired
    private CompanyRepository cmprepo;

    @Autowired
    private DepartmentRepository deptrepo;

    @Autowired
    private AuditLogRepository auditlogrepo;

    @Autowired
    private TrainingRepository trainingRepository;

    @Autowired
    private EmployeeKpiRepository employeeKpiRepository;

    @Autowired
    private LeaveBalanceRepository leaveBalanceRepository;

    @Autowired
    private LeaveRequestRepository leaveRequestRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private EmployeeRoleRepository employeeRoleRepository;

    @Autowired
    private SkillRepository skillRepository;

    @Autowired
    private EmployeeSkillRepository employeeSkillRepository;

    @Autowired
    private KpiMasterRepository kpiMasterRepository;

    @Autowired
    private KpiAlertRepository kpiAlertRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private AuthSessionRepository authSessionRepository; // Assumed repository for auth_session
    
    @Autowired
    RoleRepository rolerepo;
    
    @Autowired
    EmployeeRoleRepository emprolerepo;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private SecurityConfig passwordencoder;



    @Value("${upload.dir.training.certificates}")
    private String certificateUploadDir;

    
    
    @Value("${upload.dir.employee.photos}")
    private String uploadDir;

    public Employee getEmployeeById(Long empId) {
        return emprepo.findByEmpId(empId).orElse(null);
    }

    
    public List<Employee> listEmployees(Long companyId, Long departmentId, String searchKeyword) {
        Specification<Employee> spec = Specification.where(null);

        if (companyId != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("empcompany").get("companyId"), companyId));
        }

        if (departmentId != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("empdepartment").get("deptId"), departmentId));
        }

        if (searchKeyword != null && !searchKeyword.isBlank()) {
            String likeKeyword = "%" + searchKeyword.toLowerCase() + "%";
            spec = spec.and((root, query, cb) ->
                    cb.or(
                            cb.like(cb.lower(root.get("empName")), likeKeyword),
                            cb.like(cb.lower(root.get("empdesignation")), likeKeyword),
                            cb.like(cb.lower(root.get("empemail")), likeKeyword)
                    )
            );
        }
        return emprepo.findAll(spec);
    }

    public Map<String, Object> createEmployee(
            Long empcompanyId,
            Long empdepartmentId,
            String empName,
            String empdesignation,
            String empemail,
            String empphone,
            MultipartFile empprofilePhotoFile,
            String emppasswordHash,
            Employee.EmployeeType empType,
            String emplocale,
            Long changedByEmpId
    ) {
        LocalDateTime currentTime = LocalDateTime.now();
        Map<String, Object> response = new HashMap<>();

        // --- Validation ---
        Optional<Company> companyOptional = cmprepo.findById(empcompanyId);
        if (companyOptional.isEmpty()) {
            response.put("status", "error");
            response.put("message", "Company not found");
            return response;
        }
        Company company = companyOptional.get();

        Optional<Employee> changedByOptional = emprepo.findById(changedByEmpId);
        if (changedByOptional.isEmpty()) {
            response.put("status", "error");
            response.put("message", "Changed by employee (admin) not found");
            return response;
        }
        Employee empchangedBy = changedByOptional.get();

        if (emprepo.findByEmpemail(empemail).isPresent()) {
            response.put("status", "error");
            response.put("message", "Email already exists");
            return response;
        }

        Department department = null;
        if (empdepartmentId != null) {
            Optional<Department> deptOptional = deptrepo.findById(empdepartmentId);
            if (deptOptional.isEmpty()) {
                response.put("status", "error");
                response.put("message", "Department not found");
                return response;
            }
            department = deptOptional.get();
        }

        // --- File Upload Handling ---
        String profilePhotoPath = null;
        if (empprofilePhotoFile != null && !empprofilePhotoFile.isEmpty()) {
            try {
                Path uploadPath = Paths.get(uploadDir);
                if (!Files.exists(uploadPath)) {
                    Files.createDirectories(uploadPath);
                }

                String fileName = UUID.randomUUID().toString() + "_" + empprofilePhotoFile.getOriginalFilename();
                Path filePath = uploadPath.resolve(fileName);
                Files.write(filePath, empprofilePhotoFile.getBytes());
                profilePhotoPath = fileName;
            } catch (IOException e) {
                e.printStackTrace();
                response.put("status", "error");
                response.put("message", "Failed to upload employee photo");
                return response;
            }
        }

        // --- Employee Creation ---
        Employee employee = new Employee();
        employee.setEmpcompany(company);
        employee.setEmpdepartment(department);
        employee.setEmpName(empName);
        employee.setEmpdesignation(empdesignation);
        employee.setEmpemail(empemail);
        employee.setEmpphone(empphone);
        employee.setEmpprofilePhoto(profilePhotoPath);
        employee.setEmppasswordHash(emppasswordHash != null && !emppasswordHash.isBlank()
                ? passwordencoder.passwordEncoder().encode(emppasswordHash)
                : null);
        employee.setEmpType(empType != null ? empType : Employee.EmployeeType.FULL_TIME);
        employee.setEmplocale(emplocale != null ? emplocale : "en_US");
        employee.setEmpdateJoined(currentTime.toLocalDate());
        employee.setEmpcreatedOn(currentTime);
        employee.setEmpupdatedOn(currentTime);
        employee.setEmpisActive(true);
        employee.setEmpisOnline(false);

        Employee savedEmployee = emprepo.save(employee);

        // --- Assign Default Role (EMPLOYEE) ---
        Role defaultRole = rolerepo.findByRoleNameAndRolecompany("EMPLOYEE", company)
                .orElseThrow(() -> new RuntimeException("Default role EMPLOYEE not found for this company"));

        EmployeeRole empRole = new EmployeeRole();
        empRole.setRoleemployee(savedEmployee);
        empRole.setRole(defaultRole);
        empRole.setRoleassignedOn(currentTime);
        empRole.setId(new EmployeeRoleId(savedEmployee.getEmpId(), defaultRole.getRoleId()));
        emprolerepo.save(empRole);

        // --- Audit Logging ---
        Map<String, Object> newValues = new HashMap<>();
        newValues.put("empId", savedEmployee.getEmpId());
        newValues.put("empName", savedEmployee.getEmpName());
        newValues.put("empemail", savedEmployee.getEmpemail());
        newValues.put("empdesignation", savedEmployee.getEmpdesignation());
        newValues.put("empphone", savedEmployee.getEmpphone());
        newValues.put("empprofilePhoto", savedEmployee.getEmpprofilePhoto());
        newValues.put("empType", savedEmployee.getEmpType());
        newValues.put("emplocale", savedEmployee.getEmplocale());
        newValues.put("empcompanyId", savedEmployee.getEmpcompany().getCompanyId());
        if (savedEmployee.getEmpdepartment() != null) {
            newValues.put("empdepartmentId", savedEmployee.getEmpdepartment().getDeptId());
        }
        newValues.put("roleAssigned", defaultRole.getRoleName());

        AuditLog auditLog = new AuditLog();
        auditLog.setLogactionType("INSERT");
        auditLog.setLogaffectedTable("employee");
        auditLog.setLogrecordId(savedEmployee.getEmpId());
        auditLog.setLogchangedBy(empchangedBy);
        auditLog.setLogchangeDate(currentTime);
        try {
            auditLog.setLognewValue(objectMapper.writeValueAsString(newValues));
        } catch (Exception e) {
            System.err.println("Failed to serialize audit log new value: " + e.getMessage());
        }
        auditlogrepo.save(auditLog);

        // --- Prepare Response ---
        response.put("empId", savedEmployee.getEmpId());
        response.put("empName", savedEmployee.getEmpName());
        response.put("empemail", savedEmployee.getEmpemail());
        response.put("empdesignation", savedEmployee.getEmpdesignation());
        response.put("empphone", savedEmployee.getEmpphone());
        response.put("empprofilePhoto", savedEmployee.getEmpprofilePhoto());
        response.put("empType", savedEmployee.getEmpType());
        response.put("emplocale", savedEmployee.getEmplocale());
        response.put("empcompanyId", savedEmployee.getEmpcompany().getCompanyId());
        response.put("empcompanyName", savedEmployee.getEmpcompany().getCompanyName());
        response.put("empdepartmentId", savedEmployee.getEmpdepartment() != null ? savedEmployee.getEmpdepartment().getDeptId() : null);
        response.put("empdepartmentName", savedEmployee.getEmpdepartment() != null ? savedEmployee.getEmpdepartment().getDeptName() : null);
        response.put("roleAssigned", defaultRole.getRoleName());
        response.put("status", "success");
        response.put("message", "Employee created successfully with default role: " + defaultRole.getRoleName());
        return response;
    }

    public Map<String, Object> updateEmployee(
            Long empId,
            Long empdepartmentId,
            String empName,
            String empdesignation,
            String empphone,
            MultipartFile empprofilePhotoFile,
            String emppasswordHash,
            Employee.EmployeeType empType,
            String emplocale,
            boolean empisActive,
            Long changedByEmpId
    ) {
        LocalDateTime currentTime = LocalDateTime.now();
        Map<String, Object> response = new HashMap<>();

        // --- Validation ---
        Optional<Employee> empOptional = emprepo.findById(empId);
        if (empOptional.isEmpty()) {
            response.put("status", "error");
            response.put("message", "Employee not found");
            return response;
        }
        Employee employee = empOptional.get();

        Optional<Employee> changedByOptional = emprepo.findById(changedByEmpId);
        if (changedByOptional.isEmpty()) {
            response.put("status", "error");
            response.put("message", "Changed by employee (admin) not found");
            return response;
        }
        Employee empchangedBy = changedByOptional.get();

        Department department = null;
        if (empdepartmentId != null) {
            Optional<Department> deptOptional = deptrepo.findById(empdepartmentId);
            if (deptOptional.isEmpty()) {
                response.put("status", "error");
                response.put("message", "Department not found");
                return response;
            }
            department = deptOptional.get();
        }

        // --- Capture Old Values for Audit ---
        Map<String, Object> oldValues = new HashMap<>();
        oldValues.put("empId", employee.getEmpId());
        oldValues.put("empName", employee.getEmpName());
        oldValues.put("empdepartmentId", employee.getEmpdepartment() != null ? employee.getEmpdepartment().getDeptId() : null);
        oldValues.put("empdesignation", employee.getEmpdesignation());
        oldValues.put("empphone", employee.getEmpphone());
        oldValues.put("empprofilePhoto", employee.getEmpprofilePhoto());
        oldValues.put("empisActive", employee.isEmpisActive());
        oldValues.put("empType", employee.getEmpType());
        oldValues.put("emplocale", employee.getEmplocale());

        // --- Employee Profile Photo Upload Handling ---
        String profilePhotoPath = employee.getEmpprofilePhoto(); // Keep existing photo if none provided

        if (empprofilePhotoFile != null && !empprofilePhotoFile.isEmpty()) {
            // Delete old photo if it exists
            if (employee.getEmpprofilePhoto() != null && !employee.getEmpprofilePhoto().isEmpty()) {
                try {
                    Path oldFilePath = Paths.get(employee.getEmpprofilePhoto()); // old stored path
                    Files.deleteIfExists(oldFilePath);
                } catch (IOException e) {
                    System.err.println("Failed to delete old employee photo: " + e.getMessage());
                    // Continue upload but log the issue
                }
            }

            // Upload new photo
            try {
                Path uploadPath = Paths.get(uploadDir);
                if (!Files.exists(uploadPath)) {
                    Files.createDirectories(uploadPath);
                }

                // Generate unique filename
                String fileName = UUID.randomUUID().toString() + "_" + empprofilePhotoFile.getOriginalFilename();
                Path filePath = uploadPath.resolve(fileName);

                // Save file
                Files.write(filePath, empprofilePhotoFile.getBytes());

                // Save full path like company logo
                profilePhotoPath = filePath.toString();

            } catch (IOException e) {
                e.printStackTrace();
                response.put("status", "error");
                response.put("message", "Failed to upload new employee photo");
                return response;
            }
        }

        employee.setEmpprofilePhoto(profilePhotoPath);

        // --- Employee Update ---
        employee.setEmpdepartment(department);
        employee.setEmpName(empName);
        employee.setEmpdesignation(empdesignation);
        employee.setEmpphone(empphone);
        if (emppasswordHash != null && !emppasswordHash.isBlank()) {
            employee.setEmppasswordHash(passwordencoder.passwordEncoder().encode(emppasswordHash));
        }
        employee.setEmpType(empType != null ? empType : employee.getEmpType());
        employee.setEmplocale(emplocale != null ? emplocale : employee.getEmplocale());
        employee.setEmpisActive(empisActive);
        employee.setEmpupdatedOn(currentTime);

        Employee updatedEmployee = emprepo.save(employee);

        // --- Audit Logging ---
        Map<String, Object> newValues = new HashMap<>();
        newValues.put("empId", updatedEmployee.getEmpId());
        newValues.put("empName", updatedEmployee.getEmpName());
        newValues.put("empdepartmentId", updatedEmployee.getEmpdepartment() != null ? updatedEmployee.getEmpdepartment().getDeptId() : null);
        newValues.put("empdesignation", updatedEmployee.getEmpdesignation());
        newValues.put("empphone", updatedEmployee.getEmpphone());
        newValues.put("empprofilePhoto", updatedEmployee.getEmpprofilePhoto());
        newValues.put("empisActive", updatedEmployee.isEmpisActive());
        newValues.put("empType", updatedEmployee.getEmpType());
        newValues.put("emplocale", updatedEmployee.getEmplocale());

        AuditLog auditLog = new AuditLog();
        auditLog.setLogactionType("UPDATE");
        auditLog.setLogaffectedTable("employee");
        auditLog.setLogrecordId(updatedEmployee.getEmpId());
        auditLog.setLogchangedBy(empchangedBy);
        auditLog.setLogchangeDate(currentTime);
        try {
            auditLog.setLogoldValue(objectMapper.writeValueAsString(oldValues));
            auditLog.setLognewValue(objectMapper.writeValueAsString(newValues));
        } catch (Exception e) {
            System.err.println("Failed to serialize audit log values: " + e.getMessage());
        }
        auditlogrepo.save(auditLog);

        response.put("empId", updatedEmployee.getEmpId());
        response.put("empName", updatedEmployee.getEmpName());
        response.put("empemail", updatedEmployee.getEmpemail());
        response.put("empdesignation", updatedEmployee.getEmpdesignation());
        response.put("empphone", updatedEmployee.getEmpphone());
        response.put("empprofilePhoto", updatedEmployee.getEmpprofilePhoto());
        response.put("empType", updatedEmployee.getEmpType());
        response.put("emplocale", updatedEmployee.getEmplocale());
        response.put("empcompanyId", updatedEmployee.getEmpcompany().getCompanyId());
        response.put("empcompanyName", updatedEmployee.getEmpcompany().getCompanyName());
        response.put("empdepartmentId", updatedEmployee.getEmpdepartment() != null ? updatedEmployee.getEmpdepartment().getDeptId() : null);
        response.put("empdepartmentName", updatedEmployee.getEmpdepartment() != null ? updatedEmployee.getEmpdepartment().getDeptName() : null);
        response.put("status", "success");
        response.put("message", "Employee updated successfully");
        return response;
    }

    
    public Map<String, Object> deleteEmployee(Long empId, Long changedByEmpId) {
        LocalDateTime currentTime = LocalDateTime.now();
        Map<String, Object> response = new HashMap<>();

        // --- Validation ---
        Optional<Employee> empOptional = emprepo.findById(empId);
        if (empOptional.isEmpty()) {
            response.put("status", "error");
            response.put("message", "Employee not found");
            return response;
        }
        Employee employee = empOptional.get();

        Optional<Employee> changedByOptional = emprepo.findById(changedByEmpId);
        if (changedByOptional.isEmpty()) {
            response.put("status", "error");
            response.put("message", "Changed by employee (admin) not found");
            return response;
        }
        Employee changedBy = changedByOptional.get();

        // --- Audit Logging: capture old values before deletion ---
        Map<String, Object> oldValues = new HashMap<>();
        oldValues.put("empId", employee.getEmpId());
        oldValues.put("empName", employee.getEmpName());
        oldValues.put("empemail", employee.getEmpemail());
        oldValues.put("empprofilePhoto", employee.getEmpprofilePhoto());
        oldValues.put("empcompanyId", employee.getEmpcompany() != null ? employee.getEmpcompany().getCompanyId() : null);
        if (employee.getEmpdepartment() != null) {
            oldValues.put("empdepartmentId", employee.getEmpdepartment().getDeptId());
        }

        // --- Delete Profile Photo File ---
        if (employee.getEmpprofilePhoto() != null && !employee.getEmpprofilePhoto().isEmpty()) {
            try {
                Path filePath = Paths.get(uploadDir, employee.getEmpprofilePhoto());
                Files.deleteIfExists(filePath);
            } catch (IOException e) {
                System.err.println("Warning: Failed to delete employee photo file for empId " + empId + ": " + e.getMessage());
            }
        }

        // --- Employee Deletion ---
        emprepo.delete(employee);

        // --- Audit Logging ---
        AuditLog auditLog = new AuditLog();
        auditLog.setLogactionType("DELETE");
        auditLog.setLogaffectedTable("employee");
        auditLog.setLogrecordId(empId);
        auditLog.setLogchangedBy(changedBy);
        auditLog.setLogchangeDate(currentTime);
        try {
            auditLog.setLogoldValue(objectMapper.writeValueAsString(oldValues));
            auditLog.setLognewValue(null);
        } catch (Exception e) {
            System.err.println("Failed to serialize audit log old value for deletion: " + e.getMessage());
        }
        auditlogrepo.save(auditLog);

        response.put("status", "success");
        response.put("message", "Employee deleted successfully");
        return response;
    }
    
    @Transactional
    public Map<String, Object> assignKpiToEmployee(Long empId, Long kpiId, Double targetValue, LocalDate periodStart, LocalDate periodEnd, Long changedByEmpId) {
        LocalDateTime currentTime = LocalDateTime.now();
        Map<String, Object> response = new HashMap<>();

        Optional<Employee> empOptional = emprepo.findById(empId);
        if (empOptional.isEmpty()) {
            response.put("status", "error");
            response.put("message", "Employee not found");
            return response;
        }
        Employee employee = empOptional.get();

        Optional<Employee> changedByOptional = emprepo.findById(changedByEmpId);
        if (changedByOptional.isEmpty()) {
            response.put("status", "error");
            response.put("message", "Changed by employee (admin) not found");
            return response;
        }
        Employee changedBy = changedByOptional.get();

        Optional<KpiMaster> kpiOptional = kpiMasterRepository.findById(kpiId);
        if (kpiOptional.isEmpty()) {
            response.put("status", "error");
            response.put("message", "KPI not found");
            return response;
        }
        KpiMaster kpi = kpiOptional.get();

        if (!kpi.isKpiisActive()) {
            response.put("status", "error");
            response.put("message", "Cannot assign inactive KPI");
            return response;
        }

        if (targetValue == null || targetValue <= 0) {
            response.put("status", "error");
            response.put("message", "Target value must be positive");
            return response;
        }

        if (periodStart != null && periodEnd != null && periodEnd.isBefore(periodStart)) {
            response.put("status", "error");
            response.put("message", "End date cannot be before start date");
            return response;
        }

        EmployeeKpi employeeKpi = new EmployeeKpi();
        employeeKpi.setEmpkpiemployee(employee);
        employeeKpi.setEmpkpi(kpi);
        employeeKpi.setEmpkpitargetValue(targetValue);
        employeeKpi.setEmpkpiachievedValue(0.0);
        employeeKpi.setEmpkpiperiodStart(periodStart);
        employeeKpi.setEmpkpiperiodEnd(periodEnd);
        employeeKpi.setEmpkpistatus(EmployeeKpi.Status.NOT_STARTED);
        employeeKpi.setEmpkpilastUpdated(currentTime);

        EmployeeKpi savedKpi = employeeKpiRepository.save(employeeKpi);

        // Audit Logging
        Map<String, Object> auditValues = new HashMap<>();
        auditValues.put("empId", empId);
        auditValues.put("action", "ASSIGN_KPI");
        auditValues.put("kpiName", kpi.getKpiName());
        auditValues.put("targetValue", targetValue);
        auditValues.put("periodStart", periodStart);
        auditValues.put("periodEnd", periodEnd);

        AuditLog auditLog = new AuditLog();
        auditLog.setLogactionType("INSERT");
        auditLog.setLogaffectedTable("employee_kpi");
        auditLog.setLogrecordId(savedKpi.getEmpkpiId());
        auditLog.setLogchangedBy(changedBy);
        auditLog.setLogchangeDate(currentTime);
        try {
            auditLog.setLognewValue(objectMapper.writeValueAsString(auditValues));
        } catch (Exception e) {
            System.err.println("Failed to serialize audit log new value: " + e.getMessage());
        }
        auditlogrepo.save(auditLog);

        response.put("status", "success");
        response.put("message", "KPI assigned successfully");
        response.put("empKpiId", savedKpi.getEmpkpiId());
        response.put("kpiName", kpi.getKpiName());
        response.put("targetValue", targetValue);
        return response;
    }

    /**
     * Updates an employee's KPI assignment.
     *
     * @param empId The ID of the employee.
     * @param empKpiId The ID of the KPI assignment.
     * @param targetValue The updated target value.
     * @param achievedValue The updated achieved value.
     * @param status The updated status.
     * @param changedByEmpId The ID of the administrator performing the action.
     * @return A map containing the status of the operation.
     */
    @Transactional
    public Map<String, Object> updateEmployeeKpi(Long empId, Long empKpiId, Double targetValue, Double achievedValue, EmployeeKpi.Status status, Long changedByEmpId) {
        LocalDateTime currentTime = LocalDateTime.now();
        Map<String, Object> response = new HashMap<>();

        Optional<Employee> empOptional = emprepo.findById(empId);
        if (empOptional.isEmpty()) {
            response.put("status", "error");
            response.put("message", "Employee not found");
            return response;
        }
        Employee employee = empOptional.get();

        Optional<Employee> changedByOptional = emprepo.findById(changedByEmpId);
        if (changedByOptional.isEmpty()) {
            response.put("status", "error");
            response.put("message", "Changed by employee (admin) not found");
            return response;
        }
        Employee changedBy = changedByOptional.get();

        Optional<EmployeeKpi> kpiOptional = employeeKpiRepository.findByEmpkpiIdAndEmpkpiemployeeEmpId(empKpiId, empId);
        if (kpiOptional.isEmpty()) {
            response.put("status", "error");
            response.put("message", "KPI assignment not found for this employee");
            return response;
        }
        EmployeeKpi employeeKpi = kpiOptional.get();

        // Audit Logging
        Map<String, Object> oldValues = new HashMap<>();
        oldValues.put("empKpiId", employeeKpi.getEmpkpiId());
        oldValues.put("targetValue", employeeKpi.getEmpkpitargetValue());
        oldValues.put("achievedValue", employeeKpi.getEmpkpiachievedValue());
        oldValues.put("status", employeeKpi.getEmpkpistatus());

        if (targetValue != null) {
            if (targetValue <= 0) {
                response.put("status", "error");
                response.put("message", "Target value must be positive");
                return response;
            }
            employeeKpi.setEmpkpitargetValue(targetValue);
        }
        if (achievedValue != null) {
            if (achievedValue < 0) {
                response.put("status", "error");
                response.put("message", "Achieved value cannot be negative");
                return response;
            }
            employeeKpi.setEmpkpiachievedValue(achievedValue);
        }
        if (status != null) {
            employeeKpi.setEmpkpistatus(status);
        }
        employeeKpi.setEmpkpilastUpdated(currentTime);

        EmployeeKpi updatedKpi = employeeKpiRepository.save(employeeKpi);

        Map<String, Object> newValues = new HashMap<>();
        newValues.put("empKpiId", updatedKpi.getEmpkpiId());
        newValues.put("targetValue", updatedKpi.getEmpkpitargetValue());
        newValues.put("achievedValue", updatedKpi.getEmpkpiachievedValue());
        newValues.put("status", updatedKpi.getEmpkpistatus());

        AuditLog auditLog = new AuditLog();
        auditLog.setLogactionType("UPDATE");
        auditLog.setLogaffectedTable("employee_kpi");
        auditLog.setLogrecordId(empKpiId);
        auditLog.setLogchangedBy(changedBy);
        auditLog.setLogchangeDate(currentTime);
        try {
            auditLog.setLogoldValue(objectMapper.writeValueAsString(oldValues));
            auditLog.setLognewValue(objectMapper.writeValueAsString(newValues));
        } catch (Exception e) {
            System.err.println("Failed to serialize audit log values: " + e.getMessage());
        }
        auditlogrepo.save(auditLog);

        response.put("status", "success");
        response.put("message", "KPI updated successfully");
        response.put("empKpiId", updatedKpi.getEmpkpiId());
        response.put("kpiName", updatedKpi.getEmpkpi().getKpiName());
        response.put("targetValue", updatedKpi.getEmpkpitargetValue());
        response.put("achievedValue", updatedKpi.getEmpkpiachievedValue());
        response.put("status", updatedKpi.getEmpkpistatus());
        return response;
    }

    /**
     * Deletes an employee's KPI assignment.
     *
     * @param empId The ID of the employee.
     * @param empKpiId The ID of the KPI assignment to delete.
     * @param changedByEmpId The ID of the administrator performing the action.
     * @return A map containing the status of the operation.
     */
    @Transactional
    public Map<String, Object> deleteEmployeeKpi(Long empId, Long empKpiId, Long changedByEmpId) {
        LocalDateTime currentTime = LocalDateTime.now();
        Map<String, Object> response = new HashMap<>();

        // Validate employee
        Optional<Employee> empOptional = emprepo.findById(empId);
        if (empOptional.isEmpty()) {
            response.put("status", "error");
            response.put("message", "Employee not found");
            return response;
        }
        Employee employee = empOptional.get();

        // Validate admin (changedBy)
        Optional<Employee> changedByOptional = emprepo.findById(changedByEmpId);
        if (changedByOptional.isEmpty()) {
            response.put("status", "error");
            response.put("message", "Changed by employee (admin) not found");
            return response;
        }
        Employee changedBy = changedByOptional.get();

        // Validate KPI assignment
        Optional<EmployeeKpi> kpiOptional = employeeKpiRepository.findByEmpkpiIdAndEmpkpiemployeeEmpId(empKpiId, empId);
        if (kpiOptional.isEmpty()) {
            response.put("status", "error");
            response.put("message", "KPI assignment not found for this employee");
            return response;
        }
        EmployeeKpi employeeKpi = kpiOptional.get();

        // Audit Logging
        Map<String, Object> auditValues = new HashMap<>();
        auditValues.put("empId", empId);
        auditValues.put("action", "DELETE_KPI");
        auditValues.put("kpiName", employeeKpi.getEmpkpi().getKpiName());
        auditValues.put("empKpiId", empKpiId);

        AuditLog auditLog = new AuditLog();
        auditLog.setLogactionType("DELETE");
        auditLog.setLogaffectedTable("employee_kpi");
        auditLog.setLogrecordId(empKpiId);
        auditLog.setLogchangedBy(changedBy);
        auditLog.setLogchangeDate(currentTime);
        try {
            auditLog.setLogoldValue(objectMapper.writeValueAsString(auditValues));
        } catch (Exception e) {
            System.err.println("Failed to serialize audit log old value: " + e.getMessage());
            response.put("status", "error");
            response.put("message", "Failed to log audit record");
            return response;
        }
        auditlogrepo.save(auditLog);

        // Delete the KPI assignment
        employeeKpiRepository.delete(employeeKpi);

        response.put("status", "success");
        response.put("message", "KPI assignment deleted successfully");
        response.put("empKpiId", empKpiId);
        return response;
    }
    
    
    // Get all KPIs assigned to a specific employee
    public List<EmployeeKpi> getAssignedKpisForEmployee(Long empId) {
        return employeeKpiRepository.findByEmpkpiemployee_EmpId(empId);
    }
    
    
    public Map<String, Object> refreshEmployeeKpi(Long empId, Long empKpiId) {
        Optional<EmployeeKpi> empKpiOpt = employeeKpiRepository.findById(empKpiId);

        if (empKpiOpt.isEmpty()) {
            return Map.of("status", "error", "message", "KPI assignment not found");
        }

        EmployeeKpi empKpi = empKpiOpt.get();

        // Ensure KPI belongs to given employee
        if (!empKpi.getEmpkpiemployee().getEmpId().equals(empId)) {
            return Map.of("status", "error", "message", "KPI does not belong to employee");
        }

        Double target = empKpi.getEmpkpitargetValue();
        Double achieved = empKpi.getEmpkpiachievedValue();

        double progressPercent = 0.0;
        if (target != null && target > 0 && achieved != null) {
            progressPercent = (achieved / target) * 100.0;
        }

        // Update entity
        empKpi.setEmpkpiprogressPercentage(progressPercent);
        empKpi.setEmpkpilastUpdated(LocalDateTime.now());

        // Auto-update status
        if (progressPercent >= 100) {
            empKpi.setEmpkpistatus(EmployeeKpi.Status.COMPLETED);
        } else if (progressPercent > 0) {
            empKpi.setEmpkpistatus(EmployeeKpi.Status.IN_PROGRESS);
        } else {
            empKpi.setEmpkpistatus(EmployeeKpi.Status.NOT_STARTED);
        }

        employeeKpiRepository.save(empKpi);

        // Prepare response
        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("empKpiId", empKpi.getEmpkpiId());
        response.put("kpiName", empKpi.getEmpkpi().getKpiName());
        response.put("targetValue", empKpi.getEmpkpitargetValue());
        response.put("achievedValue", empKpi.getEmpkpiachievedValue());
        response.put("progressPercent", progressPercent);
        response.put("statusValue", empKpi.getEmpkpistatus().name());
        response.put("lastUpdated", empKpi.getEmpkpilastUpdated());

        return response;
    }
    
    /**
     * Triggers a KPI alert for an employee if the achieved value is below the threshold.
     *
     * @param empId The ID of the employee.
     * @param empKpiId The ID of the KPI assignment.
     * @param changedByEmpId The ID of the administrator performing the action.
     * @return A map containing the status of the operation.
     */
    @Transactional
    public Map<String, Object> triggerKpiAlert(Long empId, Long empKpiId, Long changedByEmpId) {
        LocalDateTime currentTime = LocalDateTime.now();
        Map<String, Object> response = new HashMap<>();

        Optional<Employee> empOptional = emprepo.findById(empId);
        if (empOptional.isEmpty()) {
            response.put("status", "error");
            response.put("message", "Employee not found");
            return response;
        }
        Employee employee = empOptional.get();

        Optional<Employee> changedByOptional = emprepo.findById(changedByEmpId);
        if (changedByOptional.isEmpty()) {
            response.put("status", "error");
            response.put("message", "Changed by employee (admin) not found");
            return response;
        }
        Employee changedBy = changedByOptional.get();

        Optional<EmployeeKpi> kpiOptional = employeeKpiRepository.findById(empKpiId);
        if (kpiOptional.isEmpty()) {
            response.put("status", "error");
            response.put("message", "KPI assignment not found");
            return response;
        }
        EmployeeKpi employeeKpi = kpiOptional.get();

        if (!employeeKpi.getEmpkpiemployee().getEmpId().equals(empId)) {
            response.put("status", "error");
            response.put("message", "KPI does not belong to this employee");
            return response;
        }

        Optional<KpiAlert> alertOptional = kpiAlertRepository.findBykpiId(empKpiId);
        if (alertOptional.isEmpty()) {
            response.put("status", "error");
            response.put("message", "No alert configured for this KPI");
            return response;
        }
        KpiAlert kpiAlert = alertOptional.get();

        if (employeeKpi.getEmpkpiachievedValue() >= kpiAlert.getKpi_360_thresholdValue()) {
            response.put("status", "error");
            response.put("message", "Achieved value is above threshold; no alert needed");
            return response;
        }

        kpiAlert.setKpi_360_lastTriggered(currentTime);
        kpiAlertRepository.save(kpiAlert);

        // Create Notification
        Notification notification = new Notification();
        notification.setKpi_360_employee(employee);
        notification.setKpi_360_message("KPI Alert: " + employeeKpi.getEmpkpi().getKpiName() + " is below threshold (" + employeeKpi.getEmpkpiachievedValue() + "/" + kpiAlert.getKpi_360_thresholdValue() + ")");
        notification.setKpi_360_notifType(Notification.NotifType.KPI_UPDATE);
        notification.setKpi_360_priority(Notification.Priority.HIGH);
        notification.setKpi_360_createdOn(currentTime);
        notification.setKpi_360_expiresOn(currentTime.plusDays(7));
        notification.setKpi_360_relatedEntity("employee_kpi");
        notification.setKpi_360_relatedEntityId(empKpiId);

        notificationRepository.save(notification);

        // Audit Logging
        Map<String, Object> auditValues = new HashMap<>();
        auditValues.put("empId", empId);
        auditValues.put("action", "TRIGGER_KPI_ALERT");
        auditValues.put("kpiName", employeeKpi.getEmpkpi().getKpiName());
        auditValues.put("empKpiId", empKpiId);
        auditValues.put("thresholdValue", kpiAlert.getKpi_360_thresholdValue());

        AuditLog auditLog = new AuditLog();
        auditLog.setLogactionType("INSERT");
        auditLog.setLogaffectedTable("kpi_alert");
        auditLog.setLogrecordId(empKpiId);
        auditLog.setLogchangedBy(changedBy);
        auditLog.setLogchangeDate(currentTime);
        try {
            auditLog.setLognewValue(objectMapper.writeValueAsString(auditValues));
        } catch (Exception e) {
            System.err.println("Failed to serialize audit log new value: " + e.getMessage());
        }
        auditlogrepo.save(auditLog);

        response.put("status", "success");
        response.put("message", "KPI alert triggered and notification sent");
        response.put("notifId", notification.getKpi_360_notifId());
        return response;
    }
    
    
    @Transactional
    public Map<String, Object> configureKpiAlert(Long kpiId, Map<String, Object> requestBody) {
    	Map<String, Object> response = new HashMap<>();
     
        Optional<KpiMaster> kpiOpt = kpiMasterRepository.findById(kpiId);
        if (kpiOpt.isEmpty()) {
            response.put("status", "error");
            response.put("message", "KPI not found");
            return response;
        }
        KpiMaster kpiMaster = kpiOpt.get();
 

        Double thresholdValue = ((Number) requestBody.get("thresholdValue")).doubleValue();
        String alertTypeStr = (String) requestBody.get("alertType");
        String condition = (String) requestBody.get("alertCondition");

        KpiAlert.AlertType alertType;
        try {
            alertType = KpiAlert.AlertType.valueOf(alertTypeStr);
        } catch (IllegalArgumentException e) {
            response.put("status", "error");
            response.put("message", "Invalid alert type");
            return response;
        }
        

        KpiAlert alert = new KpiAlert();
        alert.setKpiMaster(kpiMaster);
        alert.setKpi_360_thresholdValue(thresholdValue);
        alert.setKpi_360_alertType(alertType);
        alert.setAlertCondition(condition);
        alert.setKpi_360_isActive(true);
        alert.setKpi_360_createdOn(LocalDateTime.now());

        kpiAlertRepository.save(alert);
        
     // 

        response.put("status", "success");
        response.put("message", "KPI alert configured");
        response.put("alertId", alert.getKpi_360_alertId());
        return response;
    }
    
    public List<Map<String, Object>> getKpiAlerts(Long kpiId) {
        List<KpiAlert> alerts = kpiAlertRepository.findByKpiMaster_KpiId(kpiId);
        return alerts.stream().map(alert -> {
            Map<String, Object> map = new HashMap<>();
            map.put("alertId", alert.getKpi_360_alertId());
            map.put("thresholdValue", alert.getKpi_360_thresholdValue());
            map.put("alertType", alert.getKpi_360_alertType().name());
            map.put("alertCondition", alert.getAlertCondition());
            map.put("isActive", alert.isKpi_360_isActive());
            map.put("createdOn", alert.getKpi_360_createdOn());
            map.put("lastTriggered", alert.getKpi_360_lastTriggered());
            return map;
        }).collect(Collectors.toList());
    }
    
    
    //kpi summary
    
    
    @Transactional(readOnly = true)
    public Map<String, Object> getCompanyKpiSummary(Long companyId) {
        Map<String, Object> response = new HashMap<>();
        try {
            Company company = cmprepo.findById(companyId).orElseThrow(() -> new RuntimeException("Company not found"));
            List<Employee> employees = emprepo.findByEmpcompany(company);

            List<Map<String, Object>> employeeSummaries = employees.stream().map(this::getEmployeeKpiSummaryMap).collect(Collectors.toList());

            double avgProgress = employeeSummaries.stream()
                    .mapToDouble(emp -> (double) emp.get("averageProgress"))
                    .average()
                    .orElse(0.0);

            int totalKpis = employeeSummaries.stream().mapToInt(emp -> (int) emp.get("totalAssigned")).sum();
            int activeKpis = employeeSummaries.stream()
                    .mapToInt(emp -> ((List<?>) emp.get("kpis")).size())
                    .sum();

            Map<String, Object> companySummary = new HashMap<>();
            companySummary.put("companyId", company.getCompanyId());
            companySummary.put("companyName", company.getCompanyName());
            companySummary.put("totalKpis", totalKpis);
            companySummary.put("activeKpis", activeKpis);
            companySummary.put("averageProgress", avgProgress);
            companySummary.put("employees", employeeSummaries);

            response.put("status", "success");
            response.put("message", "Company KPI summary retrieved successfully");
            response.put("data", companySummary);
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "Failed to retrieve company KPI summary");
            response.put("error", e.getMessage());
        }
        return response;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getEmployeeKpiSummary(Long empId) {
        Map<String, Object> response = new HashMap<>();
        try {
            Employee employee = emprepo.findById(empId).orElseThrow(() -> new RuntimeException("Employee not found"));
            Map<String, Object> summary = getEmployeeKpiSummaryMap(employee);

            response.put("status", "success");
            response.put("message", "Employee KPI summary retrieved successfully");
            response.put("data", summary);
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "Failed to retrieve employee KPI summary");
            response.put("error", e.getMessage());
        }
        return response;
    }

    private Map<String, Object> getEmployeeKpiSummaryMap(Employee employee) {
        List<EmployeeKpi> empKpis = employeeKpiRepository.findByEmpkpiemployee_EmpId(employee.getEmpId());

        List<Map<String, Object>> kpiList = empKpis.stream().map(kpi -> {
            Map<String, Object> kpiMap = new HashMap<>();
            kpiMap.put("kpiId", kpi.getEmpkpi().getKpiId());
            kpiMap.put("kpiName", kpi.getEmpkpi().getKpiName());
            kpiMap.put("targetValue", kpi.getEmpkpitargetValue());
            kpiMap.put("achievedValue", kpi.getEmpkpiachievedValue());
            kpiMap.put("progress", kpi.getEmpkpitargetValue() > 0
                    ? (kpi.getEmpkpiachievedValue() / kpi.getEmpkpitargetValue()) * 100
                    : 0.0);
            kpiMap.put("status", kpi.getEmpkpistatus().name());
            kpiMap.put("periodStart", kpi.getEmpkpiperiodStart());
            kpiMap.put("periodEnd", kpi.getEmpkpiperiodEnd());
            return kpiMap;
        }).collect(Collectors.toList());

        double avgProgress = kpiList.stream()
                .mapToDouble(kpi -> (double) kpi.get("progress"))
                .average()
                .orElse(0.0);

        Map<String, Object> empSummary = new HashMap<>();
        empSummary.put("empId", employee.getEmpId());
        empSummary.put("empName", employee.getEmpName());
        empSummary.put("totalAssigned", empKpis.size());
        empSummary.put("completed", empKpis.stream().filter(k -> k.getEmpkpistatus() == EmployeeKpi.Status.COMPLETED).count());
        empSummary.put("pending", empKpis.stream().filter(k -> k.getEmpkpistatus() != EmployeeKpi.Status.COMPLETED).count());
        empSummary.put("averageProgress", avgProgress);
        empSummary.put("kpis", kpiList);

        return empSummary;
    }

    public byte[] exportKpiReport(Long companyId, String period, String format) {
        try {
            if ("pdf".equalsIgnoreCase(format)) {
                return generatePdfReport(companyId, period);
            } else if ("excel".equalsIgnoreCase(format)) {
                return generateExcelReport(companyId, period);
            } else {
                throw new IllegalArgumentException("Unsupported format: " + format);
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate KPI report", e);
        }
    }

    private byte[] generatePdfReport(Long companyId, String period) throws IOException {
        Map<String, Object> companySummary = getCompanyKpiSummary(companyId).get("data") instanceof Map ? 
                                              (Map<String, Object>) getCompanyKpiSummary(companyId).get("data") : new HashMap<>();

        try (PDDocument document = new PDDocument(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);

            PDPageContentStream content = new PDPageContentStream(document, page);
            float y = 750;
            float margin = 50;
            float lineHeight = 15;

            // Header
            writeLine(content, "KPI Report", margin, y, PDType1Font.HELVETICA_BOLD, 16);
            y -= lineHeight * 2;
            writeLine(content, "Company: " + companySummary.get("companyName"), margin, y, PDType1Font.HELVETICA_BOLD, 12);
            y -= lineHeight;
            writeLine(content, "Period: " + period, margin, y, PDType1Font.HELVETICA, 12);
            y -= lineHeight;
            writeLine(content, "Generated on: " + LocalDate.now(), margin, y, PDType1Font.HELVETICA, 12);
            y -= lineHeight * 2;

            // Table header
            writeLine(content, "Employee", margin, y, PDType1Font.HELVETICA_BOLD, 12);
            writeLine(content, "KPI", margin + 150, y, PDType1Font.HELVETICA_BOLD, 12);
            writeLine(content, "Target", margin + 300, y, PDType1Font.HELVETICA_BOLD, 12);
            writeLine(content, "Achieved", margin + 370, y, PDType1Font.HELVETICA_BOLD, 12);
            writeLine(content, "Progress %", margin + 450, y, PDType1Font.HELVETICA_BOLD, 12);
            y -= lineHeight;

            // Employee KPI data
            List<Map<String, Object>> employees = (List<Map<String, Object>>) companySummary.get("employees");
            if (employees != null) {
                for (Map<String, Object> emp : employees) {
                    String empName = (String) emp.get("empName");
                    List<Map<String, Object>> kpis = (List<Map<String, Object>>) emp.get("kpis");

                    for (Map<String, Object> kpi : kpis) {
                        if (y < 50) { // page break
                            content.close(); // close old content stream
                            page = new PDPage(PDRectangle.A4);
                            document.addPage(page);
                            content = new PDPageContentStream(document, page); // new content stream
                            y = 750;
                        }

                        writeLine(content, empName, margin, y, PDType1Font.HELVETICA, 10);
                        writeLine(content, (String) kpi.get("kpiName"), margin + 150, y, PDType1Font.HELVETICA, 10);
                        writeLine(content, String.valueOf(kpi.get("targetValue")), margin + 300, y, PDType1Font.HELVETICA, 10);
                        writeLine(content, String.valueOf(kpi.get("achievedValue")), margin + 370, y, PDType1Font.HELVETICA, 10);
                        writeLine(content, String.format("%.2f", kpi.get("progress")), margin + 450, y, PDType1Font.HELVETICA, 10);
                        y -= lineHeight;
                    }
                    y -= lineHeight; // extra space after each employee
                }
            }

            content.close(); // close last content stream
            document.save(out);
            return out.toByteArray();
        }
    }

    private void writeLine(PDPageContentStream content, String text, float x, float y, PDType1Font font, int size) throws IOException {
        content.beginText();
        content.setFont(font, size);
        content.newLineAtOffset(x, y);
        content.showText(text);
        content.endText();
    }

    // ------------------- Excel Generation -------------------
    private byte[] generateExcelReport(Long companyId, String period) throws IOException {
        try (XSSFWorkbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("KPI Report");

            // Header row
            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("Company ID");
            header.createCell(1).setCellValue("Period");
            header.createCell(2).setCellValue("Generated On");

            // Data row
            Row data = sheet.createRow(1);
            data.createCell(0).setCellValue(companyId);
            data.createCell(1).setCellValue(period);
            data.createCell(2).setCellValue(LocalDate.now().toString());

            workbook.write(out);
            return out.toByteArray();
        }
    }
    
    
    
    

    
    
    
   


    public Map<String, Object> getEmployeeKpis(Long empId, Long changedByEmpId, LocalDate startDate, LocalDate endDate) {
        LocalDateTime currentTime = LocalDateTime.now();
        Map<String, Object> response = new HashMap<>();

        // --- Validation ---
        Optional<Employee> empOptional = emprepo.findById(empId);
        if (empOptional.isEmpty()) {
            response.put("status", "error");
            response.put("message", "Employee not found");
            return response;
        }
        Employee employee = empOptional.get();

        Optional<Employee> changedByOptional = emprepo.findById(changedByEmpId);
        if (changedByOptional.isEmpty()) {
            response.put("status", "error");
            response.put("message", "Changed by employee (admin) not found");
            return response;
        }
        Employee changedBy = changedByOptional.get();

//        // --- Fetch KPIs ---
//        List<EmployeeKpi> kpis = startDate != null && endDate != null
//                ? employeeKpiRepository.findByEmpkpiemployee_EmpIdAndEmpkpiperiodRange(empId, startDate, endDate)
//                : employeeKpiRepository.findByEmpkpiemployee_EmpId(empId);
        List<EmployeeKpi> kpis = (startDate != null && endDate != null)
                ? employeeKpiRepository.findByEmpkpiemployee_EmpIdAndEmpkpiperiodRange(empId, startDate, endDate)
                : employeeKpiRepository.findByEmpkpiemployee_EmpId(empId);


        List<Map<String, Object>> kpiList = kpis.stream().map(k -> {
            Map<String, Object> kpiMap = new HashMap<>();
            kpiMap.put("empKpiId", k.getEmpkpiId());
            kpiMap.put("targetValue", k.getEmpkpitargetValue());
            kpiMap.put("achievedValue", k.getEmpkpiachievedValue());
            kpiMap.put("periodStart", k.getEmpkpiperiodStart());
            kpiMap.put("periodEnd", k.getEmpkpiperiodEnd());
            kpiMap.put("progressPercentage", k.getEmpkpiprogressPercentage());
            kpiMap.put("lastUpdated", k.getEmpkpilastUpdated());
            kpiMap.put("status", k.getEmpkpistatus());
            kpiMap.put("kpiName", k.getEmpkpi().getKpiName());
            kpiMap.put("kpiCategory", k.getEmpkpi().getKpicategory());
            kpiMap.put("kpiDescription", k.getEmpkpi().getKpidescription());
            kpiMap.put("kpiWeightage", k.getEmpkpi().getKpiweightage());
            return kpiMap;
        }).toList();

        // --- Audit Logging ---
        Map<String, Object> auditValues = new HashMap<>();
        auditValues.put("empId", empId);
        auditValues.put("action", "VIEW_KPIS");
        auditValues.put("kpiCount", kpis.size());
        if (startDate != null && endDate != null) {
            auditValues.put("startDate", startDate);
            auditValues.put("endDate", endDate);
        }

        AuditLog auditLog = new AuditLog();
        auditLog.setLogactionType("SELECT");
        auditLog.setLogaffectedTable("employee_kpi");
        auditLog.setLogrecordId(empId);
        auditLog.setLogchangedBy(changedBy);
        auditLog.setLogchangeDate(currentTime);
        try {
            auditLog.setLognewValue(objectMapper.writeValueAsString(auditValues));
        } catch (Exception e) {
            System.err.println("Failed to serialize audit log value: " + e.getMessage());
        }
        auditlogrepo.save(auditLog);

        // --- Prepare Response ---
        response.put("kpis", kpiList);
        response.put("status", "success");
        response.put("message", "Employee KPIs retrieved successfully");
        return response;
    }

    
    // Existing methods (getEmployeeById, listEmployees, createEmployee, updateEmployee, deleteEmployee, getEmployeeTrainings, getEmployeeKpis) remain unchanged.

    public Optional<Employee> getEmployeeByEmail(String email) {
        return emprepo.findByEmpemail(email);
    }

    /**
     * Retrieves all roles assigned to a specific employee.
     *
     * @param empId The ID of the employee.
     * @param changedByEmpId The ID of the administrator performing the action.
     * @return A map containing the roles or an error message.
     */
    @Transactional
    public Map<String, Object> getEmployeeRoles(Long empId, Long changedByEmpId) {
        LocalDateTime currentTime = LocalDateTime.now();
        Map<String, Object> response = new HashMap<>();

        Optional<Employee> empOptional = emprepo.findById(empId);
        if (empOptional.isEmpty()) {
            response.put("status", "error");
            response.put("message", "Employee not found");
            return response;
        }
        Employee employee = empOptional.get();

        Optional<Employee> changedByOptional = emprepo.findById(changedByEmpId);
        if (changedByOptional.isEmpty()) {
            response.put("status", "error");
            response.put("message", "Changed by employee (admin) not found");
            return response;
        }
        Employee changedBy = changedByOptional.get();

        List<EmployeeRole> employeeRoles = employeeRoleRepository.findByRoleemployee_EmpId(empId);
        List<Map<String, Object>> rolesList = employeeRoles.stream().map(employeeRole -> {
            Role role = employeeRole.getRole();
            Map<String, Object> roleMap = new HashMap<>();
            roleMap.put("roleId", role.getRoleId());
            roleMap.put("roleName", role.getRoleName());
            roleMap.put("description", role.getRoledescription());
            roleMap.put("isAdmin", role.isRoleisAdmin());
            return roleMap;
        }).collect(Collectors.toList());

        // Audit Logging
        Map<String, Object> auditValues = new HashMap<>();
        auditValues.put("empId", empId);
        auditValues.put("action", "VIEW_ROLES");
        auditValues.put("roleCount", employeeRoles.size());

        AuditLog auditLog = new AuditLog();
        auditLog.setLogactionType("SELECT");
        auditLog.setLogaffectedTable("employee_role");
        auditLog.setLogrecordId(empId);
        auditLog.setLogchangedBy(changedBy);
        auditLog.setLogchangeDate(currentTime);
        try {
            auditLog.setLognewValue(objectMapper.writeValueAsString(auditValues));
        } catch (Exception e) {
            System.err.println("Failed to serialize audit log value: " + e.getMessage());
        }
        auditlogrepo.save(auditLog);

        response.put("roles", rolesList);
        response.put("status", "success");
        response.put("message", "Employee roles retrieved successfully");
        return response;
    }

    /**
     * Assigns one or more roles to an employee.
     *
     * @param empId The ID of the employee.
     * @param roleIds The list of role IDs to assign.
     * @param changedByEmpId The ID of the administrator performing the action.
     * @return A map containing the status of the operation.
     */
    @Transactional
    public Map<String, Object> assignRolesToEmployee(Long empId, List<Long> roleIds, Long changedByEmpId) {
        LocalDateTime currentTime = LocalDateTime.now();
        Map<String, Object> response = new HashMap<>();

        Optional<Employee> empOptional = emprepo.findById(empId);
        if (empOptional.isEmpty()) {
            response.put("status", "error");
            response.put("message", "Employee not found");
            return response;
        }
        Employee employee = empOptional.get();

        Optional<Employee> changedByOptional = emprepo.findById(changedByEmpId);
        if (changedByOptional.isEmpty()) {
            response.put("status", "error");
            response.put("message", "Changed by employee (admin) not found");
            return response;
        }
        Employee changedBy = changedByOptional.get();

        List<Role> rolesToAssign = roleRepository.findAllById(roleIds);
        if (rolesToAssign.size() != roleIds.size()) {
            response.put("status", "error");
            response.put("message", "One or more roles not found");
            return response;
        }

        // Ensure roles belong to the same company as the employee
        Long empCompanyId = employee.getEmpcompany().getCompanyId();
        boolean validRoles = rolesToAssign.stream()
                .allMatch(role -> role.getRolecompany().getCompanyId().equals(empCompanyId));
        if (!validRoles) {
            response.put("status", "error");
            response.put("message", "One or more roles do not belong to the employee's company");
            return response;
        }

        List<Long> existingRoleIds = employeeRoleRepository.findByRoleemployee_EmpId(empId).stream()
                .map(er -> er.getRole().getRoleId())
                .collect(Collectors.toList());

        List<EmployeeRole> newAssignments = rolesToAssign.stream()
                .filter(role -> !existingRoleIds.contains(role.getRoleId()))
                .map(role -> {
                    EmployeeRole employeeRole = new EmployeeRole();
                    EmployeeRoleId employeeRoleId = new EmployeeRoleId();
                    employeeRoleId.setEmpId(empId);
                    employeeRoleId.setRoleId(role.getRoleId());
                    employeeRole.setId(employeeRoleId);
                    employeeRole.setRoleemployee(employee);
                    employeeRole.setRole(role);
                    return employeeRole;
                })
                .collect(Collectors.toList());

        employeeRoleRepository.saveAll(newAssignments);

        // Audit Logging
        Map<String, Object> auditValues = new HashMap<>();
        auditValues.put("empId", empId);
        auditValues.put("action", "ASSIGN_ROLES");
        auditValues.put("rolesAssigned", newAssignments.stream().map(er -> er.getRole().getRoleName()).collect(Collectors.toList()));

        AuditLog auditLog = new AuditLog();
        auditLog.setLogactionType("INSERT");
        auditLog.setLogaffectedTable("employee_role");
        auditLog.setLogrecordId(empId);
        auditLog.setLogchangedBy(changedBy);
        auditLog.setLogchangeDate(currentTime);
        try {
            auditLog.setLognewValue(objectMapper.writeValueAsString(auditValues));
        } catch (Exception e) {
            System.err.println("Failed to serialize audit log new value: " + e.getMessage());
        }
        auditlogrepo.save(auditLog);

        response.put("status", "success");
        response.put("message", "Roles assigned successfully");
        response.put("rolesAssigned", newAssignments.stream().map(er -> er.getRole().getRoleName()).collect(Collectors.toList()));
        return response;
    }

    /**
     * Removes a specific role from an employee.
     *
     * @param empId The ID of the employee.
     * @param roleId The ID of the role to remove.
     * @param changedByEmpId The ID of the administrator performing the action.
     * @return A map containing the status of the operation.
     */
    @Transactional
    public Map<String, Object> removeRoleFromEmployee(Long empId, Long roleId, Long changedByEmpId) {
        LocalDateTime currentTime = LocalDateTime.now();
        Map<String, Object> response = new HashMap<>();

        Optional<Employee> empOptional = emprepo.findById(empId);
        if (empOptional.isEmpty()) {
            response.put("status", "error");
            response.put("message", "Employee not found");
            return response;
        }
        Employee employee = empOptional.get();

        Optional<Employee> changedByOptional = emprepo.findById(changedByEmpId);
        if (changedByOptional.isEmpty()) {
            response.put("status", "error");
            response.put("message", "Changed by employee (admin) not found");
            return response;
        }
        Employee changedBy = changedByOptional.get();

        Optional<EmployeeRole> employeeRoleOptional = employeeRoleRepository.findByRoleemployee_EmpIdAndRole_RoleId(empId, roleId);
        if (employeeRoleOptional.isEmpty()) {
            response.put("status", "error");
            response.put("message", "Role assignment not found for this employee");
            return response;
        }
        EmployeeRole employeeRole = employeeRoleOptional.get();

        // Audit Logging
        Map<String, Object> auditValues = new HashMap<>();
        auditValues.put("empId", empId);
        auditValues.put("action", "REMOVE_ROLE");
        auditValues.put("roleRemoved", employeeRole.getRole().getRoleName());

        AuditLog auditLog = new AuditLog();
        auditLog.setLogactionType("DELETE");
        auditLog.setLogaffectedTable("employee_role");
        auditLog.setLogrecordId(empId);
        auditLog.setLogchangedBy(changedBy);
        auditLog.setLogchangeDate(currentTime);
        try {
            auditLog.setLogoldValue(objectMapper.writeValueAsString(auditValues));
        } catch (Exception e) {
            System.err.println("Failed to serialize audit log old value: " + e.getMessage());
        }
        auditlogrepo.save(auditLog);

        employeeRoleRepository.delete(employeeRole);

        response.put("status", "success");
        response.put("message", "Role removed successfully");
        return response;
    }

    /**
     * Retrieves an employee's skills.
     *
     * @param empId The ID of the employee.
     * @param changedByEmpId The ID of the administrator or employee performing the action.
     * @return A map containing the skills or an error message.
     */
    @Transactional
    public Map<String, Object> getEmployeeSkills(Long empId, Long changedByEmpId) {
        LocalDateTime currentTime = LocalDateTime.now();
        Map<String, Object> response = new HashMap<>();

        Optional<Employee> empOptional = emprepo.findById(empId);
        if (empOptional.isEmpty()) {
            response.put("status", "error");
            response.put("message", "Employee not found");
            return response;
        }
        Employee employee = empOptional.get();

        Optional<Employee> changedByOptional = emprepo.findById(changedByEmpId);
        if (changedByOptional.isEmpty()) {
            response.put("status", "error");
            response.put("message", "Changed by employee (admin) not found");
            return response;
        }
        Employee changedBy = changedByOptional.get();

        List<EmployeeSkill> employeeSkills = employeeSkillRepository.findByEmpskillemployee_EmpId(empId);
        List<Map<String, Object>> skillsList = employeeSkills.stream().map(employeeSkill -> {
            Skill skill = employeeSkill.getEmpskillskill();
            Map<String, Object> skillMap = new HashMap<>();
            skillMap.put("skillId", skill.getSkillId());
            skillMap.put("skillName", skill.getSkillName());
            skillMap.put("category", skill.getCategory());
            skillMap.put("proficiency", employeeSkill.getEmpskillproficiency());
            skillMap.put("certified", employeeSkill.isEmpskillcertified());
            return skillMap;
        }).collect(Collectors.toList());

        // Audit Logging
        Map<String, Object> auditValues = new HashMap<>();
        auditValues.put("empId", empId);
        auditValues.put("action", "VIEW_SKILLS");
        auditValues.put("skillCount", employeeSkills.size());

        AuditLog auditLog = new AuditLog();
        auditLog.setLogactionType("SELECT");
        auditLog.setLogaffectedTable("employee_skill");
        auditLog.setLogrecordId(empId);
        auditLog.setLogchangedBy(changedBy);
        auditLog.setLogchangeDate(currentTime);
        try {
            auditLog.setLognewValue(objectMapper.writeValueAsString(auditValues));
        } catch (Exception e) {
            System.err.println("Failed to serialize audit log value: " + e.getMessage());
        }
        auditlogrepo.save(auditLog);

        response.put("skills", skillsList);
        response.put("status", "success");
        response.put("message", "Employee skills retrieved successfully");
        return response;
    }

    /**
     * Assigns a skill to an employee.
     *
     * @param empId The ID of the employee.
     * @param skillId The ID of the skill.
     * @param proficiency The proficiency level (Beginner, Intermediate, Expert).
     * @param certified Whether the skill is certified.
     * @param changedByEmpId The ID of the administrator performing the action.
     * @return A map containing the status of the operation.
     */
    @Transactional
    public Map<String, Object> assignSkillToEmployee(Long empId, Long skillId, EmployeeSkill.Proficiency proficiency, boolean certified, Long changedByEmpId) {
        LocalDateTime currentTime = LocalDateTime.now();
        Map<String, Object> response = new HashMap<>();

        Optional<Employee> empOptional = emprepo.findById(empId);
        if (empOptional.isEmpty()) {
            response.put("status", "error");
            response.put("message", "Employee not found");
            return response;
        }
        Employee employee = empOptional.get();

        Optional<Employee> changedByOptional = emprepo.findById(changedByEmpId);
        if (changedByOptional.isEmpty()) {
            response.put("status", "error");
            response.put("message", "Changed by employee (admin) not found");
            return response;
        }
        Employee changedBy = changedByOptional.get();

        Optional<Skill> skillOptional = skillRepository.findById(skillId);
        if (skillOptional.isEmpty()) {
            response.put("status", "error");
            response.put("message", "Skill not found");
            return response;
        }
        Skill skill = skillOptional.get();

        if (!skill.isSkillisActive()) {
            response.put("status", "error");
            response.put("message", "Cannot assign inactive skill");
            return response;
        }

        Optional<EmployeeSkill> existingSkill = employeeSkillRepository.findByEmpskillemployee_EmpIdAndEmpskillskill_SkillId(empId, skillId);
        if (existingSkill.isPresent()) {
            response.put("status", "error");
            response.put("message", "Skill already assigned to employee");
            return response;
        }

        EmployeeSkill employeeSkill = new EmployeeSkill();
        EmployeeSkillId employeeSkillId = new EmployeeSkillId();
        employeeSkillId.setEmpskillempId(empId);
        employeeSkillId.setEmpskillskillId(skillId);
        employeeSkill.setKpi_360_id(employeeSkillId);
        employeeSkill.setEmpskillemployee(employee);
        employeeSkill.setEmpskillskill(skill);
        employeeSkill.setEmpskillproficiency(proficiency);
        employeeSkill.setEmpskillcertified(certified);

        employeeSkillRepository.save(employeeSkill);

        // Audit Logging
        Map<String, Object> auditValues = new HashMap<>();
        auditValues.put("empId", empId);
        auditValues.put("action", "ASSIGN_SKILL");
        auditValues.put("skillName", skill.getSkillName());
        auditValues.put("proficiency", proficiency);
        auditValues.put("certified", certified);

        AuditLog auditLog = new AuditLog();
        auditLog.setLogactionType("INSERT");
        auditLog.setLogaffectedTable("employee_skill");
        auditLog.setLogrecordId(empId);
        auditLog.setLogchangedBy(changedBy);
        auditLog.setLogchangeDate(currentTime);
        try {
            auditLog.setLognewValue(objectMapper.writeValueAsString(auditValues));
        } catch (Exception e) {
            System.err.println("Failed to serialize audit log new value: " + e.getMessage());
        }
        auditlogrepo.save(auditLog);

        response.put("status", "success");
        response.put("message", "Skill assigned successfully");
        response.put("skillId", skill.getSkillId());
        response.put("skillName", skill.getSkillName());
        response.put("proficiency", proficiency);
        response.put("certified", certified);
        return response;
    }

    /**
     * Updates an employee's skill proficiency or certification status.
     *
     * @param empId The ID of the employee.
     * @param skillId The ID of the skill.
     * @param proficiency The updated proficiency level.
     * @param certified The updated certification status.
     * @param changedByEmpId The ID of the administrator performing the action.
     * @return A map containing the status of the operation.
     */
    @Transactional
    public Map<String, Object> updateEmployeeSkill(Long empId, Long skillId, EmployeeSkill.Proficiency proficiency, boolean certified, Long changedByEmpId) {
        LocalDateTime currentTime = LocalDateTime.now();
        Map<String, Object> response = new HashMap<>();

        Optional<Employee> empOptional = emprepo.findById(empId);
        if (empOptional.isEmpty()) {
            response.put("status", "error");
            response.put("message", "Employee not found");
            return response;
        }
        Employee employee = empOptional.get();

        Optional<Employee> changedByOptional = emprepo.findById(changedByEmpId);
        if (changedByOptional.isEmpty()) {
            response.put("status", "error");
            response.put("message", "Changed by employee (admin) not found");
            return response;
        }
        Employee changedBy = changedByOptional.get();

        Optional<EmployeeSkill> employeeSkillOptional = employeeSkillRepository.findByEmpskillemployee_EmpIdAndEmpskillskill_SkillId(empId, skillId);
        if (employeeSkillOptional.isEmpty()) {
            response.put("status", "error");
            response.put("message", "Skill assignment not found");
            return response;
        }
        EmployeeSkill employeeSkill = employeeSkillOptional.get();

        // Audit Logging
        Map<String, Object> oldValues = new HashMap<>();
        oldValues.put("empId", empId);
        oldValues.put("skillId", skillId);
        oldValues.put("proficiency", employeeSkill.getEmpskillproficiency());
        oldValues.put("certified", employeeSkill.isEmpskillcertified());

        employeeSkill.setEmpskillproficiency(proficiency);
        employeeSkill.setEmpskillcertified(certified);
        employeeSkillRepository.save(employeeSkill);

        Map<String, Object> newValues = new HashMap<>();
        newValues.put("empId", empId);
        newValues.put("skillId", skillId);
        newValues.put("proficiency", proficiency);
        newValues.put("certified", certified);

        AuditLog auditLog = new AuditLog();
        auditLog.setLogactionType("UPDATE");
        auditLog.setLogaffectedTable("employee_skill");
        auditLog.setLogrecordId(empId);
        auditLog.setLogchangedBy(changedBy);
        auditLog.setLogchangeDate(currentTime);
        try {
            auditLog.setLogoldValue(objectMapper.writeValueAsString(oldValues));
            auditLog.setLognewValue(objectMapper.writeValueAsString(newValues));
        } catch (Exception e) {
            System.err.println("Failed to serialize audit log values: " + e.getMessage());
        }
        auditlogrepo.save(auditLog);

        response.put("status", "success");
        response.put("message", "Skill updated successfully");
        response.put("skillId", skillId);
        response.put("proficiency", proficiency);
        response.put("certified", certified);
        return response;
    }

    /**
     * Removes a skill from an employee.
     *
     * @param empId The ID of the employee.
     * @param skillId The ID of the skill to remove.
     * @param changedByEmpId The ID of the administrator performing the action.
     * @return A map containing the status of the operation.
     */
    @Transactional
    public Map<String, Object> removeSkillFromEmployee(Long empId, Long skillId, Long changedByEmpId) {
        LocalDateTime currentTime = LocalDateTime.now();
        Map<String, Object> response = new HashMap<>();

        Optional<Employee> empOptional = emprepo.findById(empId);
        if (empOptional.isEmpty()) {
            response.put("status", "error");
            response.put("message", "Employee not found");
            return response;
        }
        Employee employee = empOptional.get();

        Optional<Employee> changedByOptional = emprepo.findById(changedByEmpId);
        if (changedByOptional.isEmpty()) {
            response.put("status", "error");
            response.put("message", "Changed by employee (admin) not found");
            return response;
        }
        Employee changedBy = changedByOptional.get();

        Optional<EmployeeSkill> employeeSkillOptional = employeeSkillRepository.findByEmpskillemployee_EmpIdAndEmpskillskill_SkillId(empId, skillId);
        if (employeeSkillOptional.isEmpty()) {
            response.put("status", "error");
            response.put("message", "Skill assignment not found");
            return response;
        }
        EmployeeSkill employeeSkill = employeeSkillOptional.get();

        // Audit Logging
        Map<String, Object> auditValues = new HashMap<>();
        auditValues.put("empId", empId);
        auditValues.put("action", "REMOVE_SKILL");
        auditValues.put("skillName", employeeSkill.getEmpskillskill().getSkillName());

        AuditLog auditLog = new AuditLog();
        auditLog.setLogactionType("DELETE");
        auditLog.setLogaffectedTable("employee_skill");
        auditLog.setLogrecordId(empId);
        auditLog.setLogchangedBy(changedBy);
        auditLog.setLogchangeDate(currentTime);
        try {
            auditLog.setLogoldValue(objectMapper.writeValueAsString(auditValues));
        } catch (Exception e) {
            System.err.println("Failed to serialize audit log old value: " + e.getMessage());
        }
        auditlogrepo.save(auditLog);

        employeeSkillRepository.delete(employeeSkill);

        response.put("status", "success");
        response.put("message", "Skill removed successfully");
        return response;
    }

    

    /**
     * Adjusts an employee's leave balance.
     *
     * @param empId The ID of the employee.
     * @param leaveType The type of leave (ANNUAL, SICK, CASUAL).
     * @param balance The new balance value.
     * @param changedByEmpId The ID of the administrator performing the action.
     * @return A map containing the status of the operation.
     */
    @Transactional
    public Map<String, Object> adjustLeaveBalance(Long empId, LeaveType leaveType, Double balance, Long changedByEmpId) {
        LocalDateTime currentTime = LocalDateTime.now();
        Map<String, Object> response = new HashMap<>();

        Optional<Employee> empOptional = emprepo.findById(empId);
        if (empOptional.isEmpty()) {
            response.put("status", "error");
            response.put("message", "Employee not found");
            return response;
        }
        Employee employee = empOptional.get();

        Optional<Employee> changedByOptional = emprepo.findById(changedByEmpId);
        if (changedByOptional.isEmpty()) {
            response.put("status", "error");
            response.put("message", "Changed by employee (admin) not found");
            return response;
        }
        Employee changedBy = changedByOptional.get();

        Optional<LeaveBalance> leaveBalanceOptional = leaveBalanceRepository.findByLeaveemployee_empIdAndLeaveType(empId, leaveType);
        LeaveBalance leaveBalance;
        if (leaveBalanceOptional.isPresent()) {
            leaveBalance = leaveBalanceOptional.get();
        } else {
            leaveBalance = new LeaveBalance();
            leaveBalance.setLeaveemployee(employee);
            leaveBalance.setLeaveType(leaveType);
            leaveBalance.setLeaveyear(LocalDate.now().getYear());
        }

        // Audit Logging
        Map<String, Object> oldValues = new HashMap<>();
        oldValues.put("empId", empId);
        oldValues.put("leaveType", leaveBalance.getLeaveType());
        oldValues.put("balance", leaveBalance.getLeavebalance());

        if (balance < 0) {
            response.put("status", "error");
            response.put("message", "Leave balance cannot be negative");
            return response;
        }

        leaveBalance.setLeavebalance(balance);
        leaveBalance.setLeavelastUpdated(currentTime);
        leaveBalanceRepository.save(leaveBalance);

        Map<String, Object> newValues = new HashMap<>();
        newValues.put("empId", empId);
        newValues.put("leaveType", leaveType);
        newValues.put("balance", balance);

        AuditLog auditLog = new AuditLog();
        auditLog.setLogactionType(leaveBalanceOptional.isPresent() ? "UPDATE" : "INSERT");
        auditLog.setLogaffectedTable("leave_balance");
        auditLog.setLogrecordId(empId);
        auditLog.setLogchangedBy(changedBy);
        auditLog.setLogchangeDate(currentTime);
        try {
            if (leaveBalanceOptional.isPresent()) {
                auditLog.setLogoldValue(objectMapper.writeValueAsString(oldValues));
            }
            auditLog.setLognewValue(objectMapper.writeValueAsString(newValues));
        } catch (Exception e) {
            System.err.println("Failed to serialize audit log values: " + e.getMessage());
        }
        auditlogrepo.save(auditLog);

        response.put("status", "success");
        response.put("message", "Leave balance adjusted successfully");
        response.put("leaveType", leaveType);
        response.put("balance", balance);
        return response;
    }

    /**
     * Approves or rejects an employee's leave request.
     *
     * @param empId The ID of the employee.
     * @param leaveReqId The ID of the leave request.
     * @param status The new status (APPROVED, REJECTED).
     * @param comments Optional comments for the decision.
     * @param changedByEmpId The ID of the administrator performing the action.
     * @return A map containing the status of the operation.
     */
//    @Transactional
//    public Map<String, Object> approveOrRejectLeaveRequest(Long empId, Long leaveReqId, LeaveRequest.Status status, String comments, Long changedByEmpId) {
//        LocalDateTime currentTime = LocalDateTime.now();
//        Map<String, Object> response = new HashMap<>();
//
//        Optional<Employee> empOptional = emprepo.findById(empId);
//        if (empOptional.isEmpty()) {
//            response.put("status", "error");
//            response.put("message", "Employee not found");
//            return response;
//        }
//        Employee employee = empOptional.get();
//
//        Optional<Employee> changedByOptional = emprepo.findById(changedByEmpId);
//        if (changedByOptional.isEmpty()) {
//            response.put("status", "error");
//            response.put("message", "Changed by employee (admin) not found");
//            return response;
//        }
//        Employee changedBy = changedByOptional.get();
//
//        Optional<LeaveRequest> leaveRequestOptional = leaveRequestRepository.findById(leaveReqId);
//        if (leaveRequestOptional.isEmpty()) {
//            response.put("status", "error");
//            response.put("message", "Leave request not found");
//            return response;
//        }
//        LeaveRequest leaveRequest = leaveRequestOptional.get();
//
//        if (!leaveRequest.getLeavereqemployee().getEmpId().equals(empId)) {
//            response.put("status", "error");
//            response.put("message", "Leave request does not belong to this employee");
//            return response;
//        }
//
//        // Audit Logging
//        Map<String, Object> oldValues = new HashMap<>();
//        oldValues.put("leaveReqId", leaveReqId);
//        oldValues.put("empId", empId);
//        oldValues.put("status", leaveRequest.getLeavereqstatus());
//
//        leaveRequest.setLeavereqstatus(status);
//        leaveRequest.setLeavereqapprovedBy(changedBy);
////        leaveRequest.setComments(comments);
//        leaveRequest.setLeaverequpdatedon(currentTime);
//        leaveRequestRepository.save(leaveRequest);
//
//        // Update leave balance if approved
////        if (status == LeaveRequest.Status.APPROVED) {
////            Optional<LeaveBalance> leaveBalanceOptional = leaveBalanceRepository.findByLeaveemployee_EmpIdAndLeaveType(empId, leaveRequest.getLeavereqType());
////            if (leaveBalanceOptional.isPresent()) {
////                LeaveBalance leaveBalance = leaveBalanceOptional.get();
////                long days = leaveRequest.getLeavereqstartDate().until(leaveRequest.getLeavereqendDate()).getDays() + 1;
////                double newBalance = leaveBalance.getLeavebalance() - days;
////                if (newBalance < 0) {
////                    response.put("status", "error");
////                    response.put("message", "Insufficient leave balance");
////                    return response;
////                }
////                leaveBalance.setLeavebalance(newBalance);
////                leaveBalance.setLeavelastUpdated(currentTime);
////                leaveBalanceRepository.save(leaveBalance);
////            }
////        }
//
//        Map<String, Object> newValues = new HashMap<>();
//        newValues.put("leaveReqId", leaveReqId);
//        newValues.put("empId", empId);
//        newValues.put("status", status);
//        newValues.put("comments", comments);
//
//        AuditLog auditLog = new AuditLog();
//        auditLog.setLogactionType("UPDATE");
//        auditLog.setLogaffectedTable("leave_request");
//        auditLog.setLogrecordId(leaveReqId);
//        auditLog.setLogchangedBy(changedBy);
//        auditLog.setLogchangeDate(currentTime);
//        try {
//            auditLog.setLogoldValue(objectMapper.writeValueAsString(oldValues));
//            auditLog.setLognewValue(objectMapper.writeValueAsString(newValues));
//        } catch (Exception e) {
//            System.err.println("Failed to serialize audit log values: " + e.getMessage());
//        }
//        auditlogrepo.save(auditLog);
//
//        // Send Notification
//        Notification notification = new Notification();
//        notification.setKpi_360_employee(employee);
//        notification.setKpi_360_message("Leave request " + (status == LeaveRequest.Status.APPROVED ? "approved" : "rejected") + " for " + leaveRequest.getLeavereqType() + " from " + leaveRequest.getLeavereqstartDate() + " to " + leaveRequest.getLeavereqendDate());
//        notification.setKpi_360_notifType(Notification.NotifType.LEAVE_APPROVAL);
//        notification.setKpi_360_priority(Notification.Priority.MEDIUM);
//        notification.setKpi_360_createdOn(currentTime);
//        notification.setKpi_360_expiresOn(currentTime.plusDays(7));
//        notification.setKpi_360_relatedEntity("leave_request");
//        notification.setKpi_360_relatedEntityId(leaveReqId);
//        notificationRepository.save(notification);
//
//        response.put("status", "success");
//        response.put("message", "Leave request " + status + " successfully");
//        response.put("leaveReqId", leaveReqId);
//        response.put("status", status);
//        return response;
//    }

    /**
     * Creates a leave request on behalf of an employee.
     *
     * @param empId The ID of the employee.
     * @param leaveType The type of leave.
     * @param startDate The start date of the leave.
     * @param endDate The end date of the leave.
     * @param reason The reason for the leave.
     * @param changedByEmpId The ID of the administrator performing the action.
     * @return A map containing the status of the operation.
     */
//    @Transactional
//    public Map<String, Object> createLeaveRequest(Long empId, LeaveRequest.LeaveType leaveType, LocalDate startDate, LocalDate endDate, String reason, Long changedByEmpId) {
//        LocalDateTime currentTime = LocalDateTime.now();
//        Map<String, Object> response = new HashMap<>();
//
//        Optional<Employee> empOptional = emprepo.findById(empId);
//        if (empOptional.isEmpty()) {
//            response.put("status", "error");
//            response.put("message", "Employee not found");
//            return response;
//        }
//        Employee employee = empOptional.get();
//
//        Optional<Employee> changedByOptional = emprepo.findById(changedByEmpId);
//        if (changedByOptional.isEmpty()) {
//            response.put("status", "error");
//            response.put("message", "Changed by employee (admin) not found");
//            return response;
//        }
//        Employee changedBy = changedByOptional.get();
//
//        if (endDate.isBefore(startDate)) {
//            response.put("status", "error");
//            response.put("message", "End date cannot be before start date");
//            return response;
//        }
//
//        long days = startDate.until(endDate).getDays() + 1;
//        Optional<LeaveBalance> leaveBalanceOptional = leaveBalanceRepository.findByLeaveemployee_EmpIdAndLeaveType(empId, leaveType);
//        if (leaveBalanceOptional.isPresent() && leaveBalanceOptional.get().getLeavebalance() < days) {
//            response.put("status", "error");
//            response.put("message", "Insufficient leave balance");
//            return response;
//        }
//
//        LeaveRequest leaveRequest = new LeaveRequest();
//        leaveRequest.setLeavereqemployee(employee);
//        leaveRequest.setLeavereqType(leaveType);
//        leaveRequest.setLeavereqstartDate(startDate);
//        leaveRequest.setLeavereqendDate(endDate);
//        leaveRequest.setLeavereqreason(reason);
//        leaveRequest.setLeavereqstatus(LeaveRequest.Status.PENDING);
////        leaveRequest.setCreatedOn(currentTime);
//        leaveRequest.setLeaverequpdatedon(currentTime);
//
//        LeaveRequest savedRequest = leaveRequestRepository.save(leaveRequest);
//
//        // Audit Logging
//        Map<String, Object> auditValues = new HashMap<>();
//        auditValues.put("empId", empId);
//        auditValues.put("action", "CREATE_LEAVE_REQUEST");
//        auditValues.put("leaveType", leaveType);
//        auditValues.put("startDate", startDate);
//        auditValues.put("endDate", endDate);
//        auditValues.put("reason", reason);
//
//        AuditLog auditLog = new AuditLog();
//        auditLog.setLogactionType("INSERT");
//        auditLog.setLogaffectedTable("leave_request");
//        auditLog.setLogrecordId(savedRequest.getLeavereqId());
//        auditLog.setLogchangedBy(changedBy);
//        auditLog.setLogchangeDate(currentTime);
//        try {
//            auditLog.setLognewValue(objectMapper.writeValueAsString(auditValues));
//        } catch (Exception e) {
//            System.err.println("Failed to serialize audit log new value: " + e.getMessage());
//        }
//        auditlogrepo.save(auditLog);
//
//        response.put("status", "success");
//        response.put("message", "Leave request created successfully");
//        response.put("leaveReqId", savedRequest.getLeavereqId());
//        response.put("leaveType", leaveType);
//        response.put("startDate", startDate);
//        response.put("endDate", endDate);
//        return response;
//    }
    
    
    /**
     * Resets MFA or authentication session for an employee.
     *
     * @param empId The ID of the employee.
     * @param changedByEmpId The ID of the administrator performing the action.
     * @return A map containing the status of the operation.
     */
    @Transactional
    public Map<String, Object> resetMfaSession(Long empId, Long changedByEmpId) {
        LocalDateTime currentTime = LocalDateTime.now();
        Map<String, Object> response = new HashMap<>();

        Optional<Employee> empOptional = emprepo.findById(empId);
        if (empOptional.isEmpty()) {
            response.put("status", "error");
            response.put("message", "Employee not found");
            return response;
        }
        Employee employee = empOptional.get();

        Optional<Employee> changedByOptional = emprepo.findById(changedByEmpId);
        if (changedByOptional.isEmpty()) {
            response.put("status", "error");
            response.put("message", "Changed by employee (admin) not found");
            return response;
        }
        Employee changedBy = changedByOptional.get();

        // Assuming auth_session table has a field to link to employee (e.g., emp_id)
        List<AuthSession> sessions = authSessionRepository.findAllByAuthemployee_EmpId(empId); // Assumed method
        if (sessions.isEmpty()) {
            response.put("status", "error");
            response.put("message", "No active sessions found for this employee");
            return response;
        }

        authSessionRepository.deleteAll(sessions);

        // Audit Logging
        Map<String, Object> auditValues = new HashMap<>();
        auditValues.put("empId", empId);
        auditValues.put("action", "RESET_MFA_SESSION");
        auditValues.put("sessionCount", sessions.size());

        AuditLog auditLog = new AuditLog();
        auditLog.setLogactionType("DELETE");
        auditLog.setLogaffectedTable("auth_session");
        auditLog.setLogrecordId(empId);
        auditLog.setLogchangedBy(changedBy);
        auditLog.setLogchangeDate(currentTime);
        try {
            auditLog.setLogoldValue(objectMapper.writeValueAsString(auditValues));
        } catch (Exception e) {
            System.err.println("Failed to serialize audit log old value: " + e.getMessage());
        }
        auditlogrepo.save(auditLog);

        // Send Notification
        Notification notification = new Notification();
        notification.setKpi_360_employee(employee);
        notification.setKpi_360_message("Your authentication session has been reset by an administrator. Please log in again.");
        notification.setKpi_360_notifType(Notification.NotifType.SYSTEM_ALERT);
        notification.setKpi_360_priority(Notification.Priority.HIGH);
        notification.setKpi_360_createdOn(currentTime);
        notification.setKpi_360_expiresOn(currentTime.plusDays(1));
        notification.setKpi_360_relatedEntity("auth_session");
        notification.setKpi_360_relatedEntityId(empId);
        notificationRepository.save(notification);

        response.put("status", "success");
        response.put("message", "MFA/Authentication session reset successfully");
        return response;
    }

    /**
     * Sends a notification to an employee.
     *
     * @param empId The ID of the employee.
     * @param message The notification message.
     * @param notifType The type of notification.
     * @param priority The priority of the notification.
     * @param expiresOn The expiration date of the notification.
     * @param relatedEntity The related entity (e.g., employee_kpi, leave_request).
     * @param relatedEntityId The ID of the related entity.
     * @param changedByEmpId The ID of the administrator performing the action.
     * @return A map containing the status of the operation.
     */
    @Transactional
    public Map<String, Object> sendNotification(Long empId, String message, Notification.NotifType notifType, Notification.Priority priority, LocalDateTime expiresOn, String relatedEntity, Long relatedEntityId, Long changedByEmpId) {
        LocalDateTime currentTime = LocalDateTime.now();
        Map<String, Object> response = new HashMap<>();

        Optional<Employee> empOptional = emprepo.findById(empId);
        if (empOptional.isEmpty()) {
            response.put("status", "error");
            response.put("message", "Employee not found");
            return response;
        }
        Employee employee = empOptional.get();

        Optional<Employee> changedByOptional = emprepo.findById(changedByEmpId);
        if (changedByOptional.isEmpty()) {
            response.put("status", "error");
            response.put("message", "Changed by employee (admin) not found");
            return response;
        }
        Employee changedBy = changedByOptional.get();

        if (message == null || message.isBlank()) {
            response.put("status", "error");
            response.put("message", "Notification message is required");
            return response;
        }

        Notification notification = new Notification();
        notification.setKpi_360_employee(employee);
        notification.setKpi_360_message(message);
        notification.setKpi_360_notifType(notifType != null ? notifType : Notification.NotifType.GENERAL);
        notification.setKpi_360_priority(priority != null ? priority : Notification.Priority.MEDIUM);
        notification.setKpi_360_createdOn(currentTime);
        notification.setKpi_360_expiresOn(expiresOn != null ? expiresOn : currentTime.plusDays(7));
        notification.setKpi_360_relatedEntity(relatedEntity);
        notification.setKpi_360_relatedEntityId(relatedEntityId);

        Notification savedNotification = notificationRepository.save(notification);

        // Audit Logging
        Map<String, Object> auditValues = new HashMap<>();
        auditValues.put("empId", empId);
        auditValues.put("action", "SEND_NOTIFICATION");
        auditValues.put("message", message);
        auditValues.put("notifType", notifType);
        auditValues.put("priority", priority);

        AuditLog auditLog = new AuditLog();
        auditLog.setLogactionType("INSERT");
        auditLog.setLogaffectedTable("notification");
        auditLog.setLogrecordId(savedNotification.getKpi_360_notifId());
        auditLog.setLogchangedBy(changedBy);
        auditLog.setLogchangeDate(currentTime);
        try {
            auditLog.setLognewValue(objectMapper.writeValueAsString(auditValues));
        } catch (Exception e) {
            System.err.println("Failed to serialize audit log new value: " + e.getMessage());
        }
        auditlogrepo.save(auditLog);

        response.put("status", "success");
        response.put("message", "Notification sent successfully");
        response.put("notifId", savedNotification.getKpi_360_notifId());
        return response;
    }

    /**
     * Retrieves audit logs for an employee.
     *
     * @param empId The ID of the employee.
     * @param changedByEmpId The ID of the administrator performing the action.
     * @param startDate Optional start date for filtering logs.
     * @param endDate Optional end date for filtering logs.
     * @return A map containing the audit logs or an error message.
     */
    @Transactional
    public Map<String, Object> getAuditLogs(Long empId, Long changedByEmpId, LocalDate startDate, LocalDate endDate) {
        LocalDateTime currentTime = LocalDateTime.now();
        Map<String, Object> response = new HashMap<>();

        Optional<Employee> empOptional = emprepo.findById(empId);
        if (empOptional.isEmpty()) {
            response.put("status", "error");
            response.put("message", "Employee not found");
            return response;
        }
        Employee employee = empOptional.get();

        Optional<Employee> changedByOptional = emprepo.findById(changedByEmpId);
        if (changedByOptional.isEmpty()) {
            response.put("status", "error");
            response.put("message", "Changed by employee (admin) not found");
            return response;
        }
        Employee changedBy = changedByOptional.get();

        Specification<AuditLog> spec = Specification.where((root, query, cb) ->
                cb.equal(root.get("logrecordId"), empId));

        if (startDate != null && endDate != null) {
            LocalDateTime startDateTime = startDate.atStartOfDay();
            LocalDateTime endDateTime = endDate.atTime(23, 59, 59);
            spec = spec.and((root, query, cb) ->
                    cb.between(root.get("logchangeDate"), startDateTime, endDateTime));
        }

        List<AuditLog> auditLogs = auditlogrepo.findAll(spec);
        List<Map<String, Object>> auditLogList = auditLogs.stream().map(log -> {
            Map<String, Object> logMap = new HashMap<>();
            logMap.put("logId", log.getLogId());
            logMap.put("actionType", log.getLogactionType());
            logMap.put("affectedTable", log.getLogaffectedTable());
            logMap.put("recordId", log.getLogrecordId());
            logMap.put("changedBy", log.getLogchangedBy().getEmpName());
            logMap.put("changeDate", log.getLogchangeDate());
            logMap.put("oldValue", log.getLogoldValue());
            logMap.put("newValue", log.getLognewValue());
            return logMap;
        }).collect(Collectors.toList());

        // Audit Logging
        Map<String, Object> auditValues = new HashMap<>();
        auditValues.put("empId", empId);
        auditValues.put("action", "VIEW_AUDIT_LOGS");
        auditValues.put("logCount", auditLogs.size());

        AuditLog auditLog = new AuditLog();
        auditLog.setLogactionType("SELECT");
        auditLog.setLogaffectedTable("audit_log");
        auditLog.setLogrecordId(empId);
        auditLog.setLogchangedBy(changedBy);
        auditLog.setLogchangeDate(currentTime);
        try {
            auditLog.setLognewValue(objectMapper.writeValueAsString(auditValues));
        } catch (Exception e) {
            System.err.println("Failed to serialize audit log new value: " + e.getMessage());
        }
        auditlogrepo.save(auditLog);

        response.put("auditLogs", auditLogList);
        response.put("status", "success");
        response.put("message", "Audit logs retrieved successfully");
        return response;
    }

    /**
     * Retrieves an employee's leave balances.
     *
     * @param empId The ID of the employee.
     * @param changedByEmpId The ID of the employee or admin performing the action.
     * @param year Optional year for filtering leave balances.
     * @return A map containing the leave balance data or an error message.
     */
    @Transactional
    public Map<String, Object> getEmployeeLeaveBalances(Long empId, Long changedByEmpId, Integer year) {
        LocalDateTime currentTime = LocalDateTime.now();
        Map<String, Object> response = new HashMap<>();

        Optional<Employee> empOptional = emprepo.findById(empId);
        if (empOptional.isEmpty()) {
            response.put("status", "error");
            response.put("message", "Employee not found");
            return response;
        }
        Employee employee = empOptional.get();

        Optional<Employee> changedByOptional = emprepo.findById(changedByEmpId);
        if (changedByOptional.isEmpty()) {
            response.put("status", "error");
            response.put("message", "Changed by employee (admin) not found");
            return response;
        }
        Employee changedBy = changedByOptional.get();

        Specification<LeaveBalance> spec = Specification.where((root, query, cb) ->
                cb.equal(root.get("empId").get("empId"), empId));

        if (year != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("year"), year));
        }

        List<LeaveBalance> leaveBalances = leaveBalanceRepository.findAll(spec);
        List<Map<String, Object>> balanceList = leaveBalances.stream().map(balance -> {
            Map<String, Object> balanceMap = new HashMap<>();
            balanceMap.put("leaveType", balance.getLeaveType());
            balanceMap.put("balance", balance.getLeavebalance());
            balanceMap.put("year", balance.getLeaveyear());
            return balanceMap;
        }).collect(Collectors.toList());

        // Audit Logging
        Map<String, Object> auditValues = new HashMap<>();
        auditValues.put("empId", empId);
        auditValues.put("action", "VIEW_LEAVE_BALANCES");
        auditValues.put("balanceCount", leaveBalances.size());
        if (year != null) {
            auditValues.put("year", year);
        }

        AuditLog auditLog = new AuditLog();
        auditLog.setLogactionType("SELECT");
        auditLog.setLogaffectedTable("leave_balance");
        auditLog.setLogrecordId(empId);
        auditLog.setLogchangedBy(changedBy);
        auditLog.setLogchangeDate(currentTime);
        try {
            auditLog.setLognewValue(objectMapper.writeValueAsString(auditValues));
        } catch (Exception e) {
            System.err.println("Failed to serialize audit log value: " + e.getMessage());
        }
        auditlogrepo.save(auditLog);

        response.put("leaveBalances", balanceList);
        response.put("status", "success");
        response.put("message", "Employee leave balances retrieved successfully");
        return response;
    }

    /**
     * Retrieves an employee's leave requests.
     *
     * @param empId The ID of the employee.
     * @param changedByEmpId The ID of the employee or admin performing the action.
     * @param startDate Optional start date for filtering leave requests.
     * @param endDate Optional end date for filtering leave requests.
     * @return A map containing the leave request data or an error message.
     */
    @Transactional
    public Map<String, Object> getEmployeeLeaveRequests(Long empId, Long changedByEmpId, LocalDate startDate, LocalDate endDate) {
        LocalDateTime currentTime = LocalDateTime.now();
        Map<String, Object> response = new HashMap<>();

        Optional<Employee> empOptional = emprepo.findById(empId);
        if (empOptional.isEmpty()) {
            response.put("status", "error");
            response.put("message", "Employee not found");
            return response;
        }
        Employee employee = empOptional.get();

        Optional<Employee> changedByOptional = emprepo.findById(changedByEmpId);
        if (changedByOptional.isEmpty()) {
            response.put("status", "error");
            response.put("message", "Changed by employee (admin) not found");
            return response;
        }
        Employee changedBy = changedByOptional.get();

        Specification<LeaveRequest> spec = Specification.where((root, query, cb) ->
                cb.equal(root.get("empId").get("empId"), empId));

        if (startDate != null && endDate != null) {
            spec = spec.and((root, query, cb) ->
                    cb.between(root.get("startDate"), startDate, endDate));
        }

        List<LeaveRequest> leaveRequests = leaveRequestRepository.findAll(spec);
        List<Map<String, Object>> requestList = leaveRequests.stream().map(request -> {
            Map<String, Object> requestMap = new HashMap<>();
            requestMap.put("leaveReqId", request.getLeavereqId());
//            requestMap.put("leaveType", request.getLeavereqType());
            requestMap.put("startDate", request.getLeavereqstartDate());
            requestMap.put("endDate", request.getLeavereqendDate());
            requestMap.put("reason", request.getLeavereqreason());
            requestMap.put("status", request.getLeavereqstatus());
            requestMap.put("approver", request.getLeavereqappliedOn() != null ? request.getLeavereqapprovedBy().getEmpName() : null);
//            requestMap.put("comments", request.getleavereq());
            return requestMap;
        }).collect(Collectors.toList());

        // Audit Logging
        Map<String, Object> auditValues = new HashMap<>();
        auditValues.put("empId", empId);
        auditValues.put("action", "VIEW_LEAVE_REQUESTS");
        auditValues.put("requestCount", leaveRequests.size());
        if (startDate != null && endDate != null) {
            auditValues.put("startDate", startDate);
            auditValues.put("endDate", endDate);
        }

        AuditLog auditLog = new AuditLog();
        auditLog.setLogactionType("SELECT");
        auditLog.setLogaffectedTable("leave_request");
        auditLog.setLogrecordId(empId);
        auditLog.setLogchangedBy(changedBy);
        auditLog.setLogchangeDate(currentTime);
        try {
            auditLog.setLognewValue(objectMapper.writeValueAsString(auditValues));
        } catch (Exception e) {
            System.err.println("Failed to serialize audit log value: " + e.getMessage());
        }
        auditlogrepo.save(auditLog);

        response.put("leaveRequests", requestList);
        response.put("status", "success");
        response.put("message", "Employee leave requests retrieved successfully");
        return response;
    }

    /**
     * Retrieves an employee's profile.
     *
     * @param empId The ID of the employee.
     * @param changedByEmpId The ID of the employee or admin performing the action.
     * @return A map containing the employee profile data or an error message.
     */
    @Transactional
    public Map<String, Object> getEmployeeProfile(Long empId, Long changedByEmpId) {
        LocalDateTime currentTime = LocalDateTime.now();
        Map<String, Object> response = new HashMap<>();

        Optional<Employee> empOptional = emprepo.findById(empId);
        if (empOptional.isEmpty()) {
            response.put("status", "error");
            response.put("message", "Employee not found");
            return response;
        }
        Employee employee = empOptional.get();

        Optional<Employee> changedByOptional = emprepo.findById(changedByEmpId);
        if (changedByOptional.isEmpty()) {
            response.put("status", "error");
            response.put("message", "Changed by employee (admin) not found");
            return response;
        }
        Employee changedBy = changedByOptional.get();

        Map<String, Object> profile = new HashMap<>();
        profile.put("empId", employee.getEmpId());
        profile.put("empName", employee.getEmpName());
        profile.put("empdesignation", employee.getEmpdesignation());
        profile.put("empemail", employee.getEmpemail());
        profile.put("empphone", employee.getEmpphone());
        profile.put("empprofilePhoto", employee.getEmpprofilePhoto());
        profile.put("empdateJoined", employee.getEmpdateJoined());
        profile.put("emplastLogin", employee.getEmplastLogin());
        profile.put("empisOnline", employee.isEmpisOnline());
        profile.put("empisActive", employee.isEmpisActive());
        profile.put("empcompanyId", employee.getEmpcompany() != null ? employee.getEmpcompany().getCompanyId() : null);
        profile.put("empdepartmentId", employee.getEmpdepartment() != null ? employee.getEmpdepartment().getDeptId() : null);
        profile.put("empdepartmentName", employee.getEmpdepartment() != null ? employee.getEmpdepartment().getDeptName() : null);
        profile.put("empType", employee.getEmpType());
        profile.put("emplocale", employee.getEmplocale());

        // Audit Logging
        Map<String, Object> auditValues = new HashMap<>();
        auditValues.put("empId", empId);
        auditValues.put("action", "VIEW_PROFILE");

        AuditLog auditLog = new AuditLog();
        auditLog.setLogactionType("SELECT");
        auditLog.setLogaffectedTable("employee");
        auditLog.setLogrecordId(empId);
        auditLog.setLogchangedBy(changedBy);
        auditLog.setLogchangeDate(currentTime);
        try {
            auditLog.setLognewValue(objectMapper.writeValueAsString(auditValues));
        } catch (Exception e) {
            System.err.println("Failed to serialize audit log value: " + e.getMessage());
        }
        auditlogrepo.save(auditLog);

        response.put("profile", profile);
        response.put("status", "success");
        response.put("message", "Employee profile retrieved successfully");
        return response;
    }
}