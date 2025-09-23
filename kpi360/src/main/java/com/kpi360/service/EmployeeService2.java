
//
//package com.kpi360.service;
//
//import com.kpi360.config.SecurityConfig;
//import com.kpi360.model.AuditLog;
//import com.kpi360.model.Company;
//import com.kpi360.model.Department;
//import com.kpi360.model.Employee;
//import com.kpi360.model.EmployeeKpi;
//import com.kpi360.model.LeaveBalance;
//import com.kpi360.model.LeaveRequest;
//import com.kpi360.model.Training;
//import com.kpi360.repository.AuditLogRepository;
//import com.kpi360.repository.CompanyRepository;
//import com.kpi360.repository.DepartmentRepository;
//import com.kpi360.repository.EmployeeKpiRepository;
//import com.kpi360.repository.EmployeeRepository;
//import com.kpi360.repository.LeaveBalanceRepository;
//import com.kpi360.repository.LeaveRequestRepository;
//import com.kpi360.repository.TrainingRepository;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.data.jpa.domain.Specification;
//import org.springframework.stereotype.Service;
//import org.springframework.web.multipart.MultipartFile;
//
//import java.io.IOException;
//import java.nio.file.Files;
//import java.nio.file.Path;
//import java.nio.file.Paths;
//import java.time.LocalDate;
//import java.time.LocalDateTime;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//import java.util.Optional;
//import java.util.UUID;
//
//@Service
//public class EmployeeService {
//
//    @Autowired
//    private EmployeeRepository emprepo;
//
//    @Autowired
//    private CompanyRepository cmprepo;
//
//    @Autowired
//    private DepartmentRepository deptrepo;
//
//    @Autowired
//    private AuditLogRepository auditlogrepo;
//    
//
//    @Autowired
//    private TrainingRepository trainingRepository;
//
//    @Autowired
//    private EmployeeKpiRepository employeeKpiRepository;
//
//    @Autowired
//    private LeaveBalanceRepository leaveBalanceRepository;
//
//    @Autowired
//    private LeaveRequestRepository leaveRequestRepository;
//
//    @Autowired
//    private ObjectMapper objectMapper;
//
//    @Autowired
//    private SecurityConfig passwordencoder; // Added to hash passwords
//
//    @Value("${upload.dir.employee.photos}")
//    private String uploadDir;
//
//    public Employee getEmployeeById(Long empId) {
//        return emprepo.findByEmpId(empId).orElse(null);
//    }
//
//    
//    public List<Employee> listEmployees(Long companyId, Long departmentId, String searchKeyword) {
//        Specification<Employee> spec = Specification.where(null);
//
//        if (companyId != null) {
//            spec = spec.and((root, query, cb) -> cb.equal(root.get("empcompany").get("companyId"), companyId));
//        }
//
//        if (departmentId != null) {
//            spec = spec.and((root, query, cb) -> cb.equal(root.get("empdepartment").get("deptId"), departmentId));
//        }
//
//        if (searchKeyword != null && !searchKeyword.isBlank()) {
//            String likeKeyword = "%" + searchKeyword.toLowerCase() + "%";
//            spec = spec.and((root, query, cb) ->
//                    cb.or(
//                            cb.like(cb.lower(root.get("empName")), likeKeyword),
//                            cb.like(cb.lower(root.get("empdesignation")), likeKeyword),
//                            cb.like(cb.lower(root.get("empemail")), likeKeyword)
//                    )
//            );
//        }
//        return emprepo.findAll(spec);
//    }
//
//    public Map<String, Object> createEmployee(
//            Long empcompanyId,
//            Long empdepartmentId,
//            String empName,
//            String empdesignation,
//            String empemail,
//            String empphone,
//            MultipartFile empprofilePhotoFile,
//            String emppasswordHash,
//            Employee.EmployeeType empType,
//            String emplocale,
//            Long changedByEmpId
//    ) {
//        LocalDateTime currentTime = LocalDateTime.now();
//        Map<String, Object> response = new HashMap<>();
//
//        // --- Validation ---
//        Optional<Company> companyOptional = cmprepo.findById(empcompanyId);
//        if (companyOptional.isEmpty()) {
//            response.put("status", "error");
//            response.put("message", "Company not found");
//            return response;
//        }
//        Company company = companyOptional.get();
//
//        Optional<Employee> changedByOptional = emprepo.findById(changedByEmpId);
//        if (changedByOptional.isEmpty()) {
//            response.put("status", "error");
//            response.put("message", "Changed by employee (admin) not found");
//            return response;
//        }
//        Employee empchangedBy = changedByOptional.get();
//
//        if (emprepo.findByEmpemail(empemail).isPresent()) {
//            response.put("status", "error");
//            response.put("message", "Email already exists");
//            return response;
//        }
//
//        Department department = null;
//        if (empdepartmentId != null) {
//            Optional<Department> deptOptional = deptrepo.findById(empdepartmentId);
//            if (deptOptional.isEmpty()) {
//                response.put("status", "error");
//                response.put("message", "Department not found");
//                return response;
//            }
//            department = deptOptional.get();
//        }
//
//        // --- File Upload Handling ---
//        String profilePhotoPath = null;
//        if (empprofilePhotoFile != null && !empprofilePhotoFile.isEmpty()) {
//            try {
//                Path uploadPath = Paths.get(uploadDir);
//                if (!Files.exists(uploadPath)) {
//                    Files.createDirectories(uploadPath);
//                }
//                
//                String fileName = UUID.randomUUID().toString() + "_" + empprofilePhotoFile.getOriginalFilename();
//                Path filePath = uploadPath.resolve(fileName);
//                Files.write(filePath, empprofilePhotoFile.getBytes());
//                profilePhotoPath = fileName;
//            } catch (IOException e) {
//                e.printStackTrace();
//                response.put("status", "error");
//                response.put("message", "Failed to upload employee photo");
//                return response;
//            }
//        }
//
//        // --- Employee Creation ---
//        Employee employee = new Employee();
//        employee.setEmpcompany(company);
//        employee.setEmpdepartment(department);
//        employee.setEmpName(empName);
//        employee.setEmpdesignation(empdesignation);
//        employee.setEmpemail(empemail);
//        employee.setEmpphone(empphone);
//        employee.setEmpprofilePhoto(profilePhotoPath);
//        // Hash the password using passwordencoder
//        employee.setEmppasswordHash(emppasswordHash != null && !emppasswordHash.isBlank() 
//            ? passwordencoder.passwordEncoder().encode(emppasswordHash) 
//            : null); // Handle case where password is not provided
//        employee.setEmpType(empType != null ? empType : Employee.EmployeeType.FULL_TIME);
//        employee.setEmplocale(emplocale != null ? emplocale : "en_US");
//        employee.setEmpdateJoined(currentTime.toLocalDate());
//        employee.setEmpcreatedOn(currentTime);
//        employee.setEmpupdatedOn(currentTime);
//        employee.setEmpisActive(true);
//        employee.setEmpisOnline(false);
//
//        Employee savedEmployee = emprepo.save(employee);
//
//        // --- Audit Logging ---
//        Map<String, Object> newValues = new HashMap<>();
//        newValues.put("empId", savedEmployee.getEmpId());
//        newValues.put("empName", savedEmployee.getEmpName());
//        newValues.put("empemail", savedEmployee.getEmpemail());
//        newValues.put("empdesignation", savedEmployee.getEmpdesignation());
//        newValues.put("empphone", savedEmployee.getEmpphone());
//        newValues.put("empprofilePhoto", savedEmployee.getEmpprofilePhoto());
//        newValues.put("empType", savedEmployee.getEmpType());
//        newValues.put("emplocale", savedEmployee.getEmplocale());
//        newValues.put("empcompanyId", savedEmployee.getEmpcompany().getCompanyId());
//        if (savedEmployee.getEmpdepartment() != null) {
//            newValues.put("empdepartmentId", savedEmployee.getEmpdepartment().getDeptId());
//        }
//
//        AuditLog auditLog = new AuditLog();
//        auditLog.setLogactionType("INSERT");
//        auditLog.setLogaffectedTable("employee");
//        auditLog.setLogrecordId(savedEmployee.getEmpId());
//        auditLog.setLogchangedBy(empchangedBy);
//        auditLog.setLogchangeDate(currentTime);
//        try {
//            auditLog.setLognewValue(objectMapper.writeValueAsString(newValues));
//        } catch (Exception e) {
//            System.err.println("Failed to serialize audit log new value: " + e.getMessage());
//        }
//        auditlogrepo.save(auditLog);
//
//        // --- Prepare Response ---
//        response.put("empId", savedEmployee.getEmpId());
//        response.put("empName", savedEmployee.getEmpName());
//        response.put("empemail", savedEmployee.getEmpemail());
//        response.put("empdesignation", savedEmployee.getEmpdesignation());
//        response.put("empphone", savedEmployee.getEmpphone());
//        response.put("empprofilePhoto", savedEmployee.getEmpprofilePhoto());
//        response.put("empType", savedEmployee.getEmpType());
//        response.put("emplocale", savedEmployee.getEmplocale());
//        response.put("empcompanyId", savedEmployee.getEmpcompany().getCompanyId());
//        response.put("empcompanyName", savedEmployee.getEmpcompany().getCompanyName());
//        response.put("empdepartmentId", savedEmployee.getEmpdepartment() != null ? savedEmployee.getEmpdepartment().getDeptId() : null);
//        response.put("empdepartmentName", savedEmployee.getEmpdepartment() != null ? savedEmployee.getEmpdepartment().getDeptName() : null);
//        response.put("status", "success");
//        response.put("message", "Employee created successfully");
//        return response;
//    }
//
//    public Map<String, Object> updateEmployee(
//            Long empId,
//            Long empdepartmentId,
//            String empName,
//            String empdesignation,
//            String empphone,
//            MultipartFile empprofilePhotoFile,
//            String emppasswordHash,
//            Employee.EmployeeType empType,
//            String emplocale,
//            boolean empisActive,
//            Long changedByEmpId
//    ) {
//        LocalDateTime currentTime = LocalDateTime.now();
//        Map<String, Object> response = new HashMap<>();
//
//        // --- Validation ---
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
//        Employee empchangedBy = changedByOptional.get();
//
//        Department department = null;
//        if (empdepartmentId != null) {
//            Optional<Department> deptOptional = deptrepo.findById(empdepartmentId);
//            if (deptOptional.isEmpty()) {
//                response.put("status", "error");
//                response.put("message", "Department not found");
//                return response;
//            }
//            department = deptOptional.get();
//        }
//
//        // --- Capture Old Values for Audit ---
//        Map<String, Object> oldValues = new HashMap<>();
//        oldValues.put("empId", employee.getEmpId());
//        oldValues.put("empName", employee.getEmpName());
//        oldValues.put("empdepartmentId", employee.getEmpdepartment() != null ? employee.getEmpdepartment().getDeptId() : null);
//        oldValues.put("empdesignation", employee.getEmpdesignation());
//        oldValues.put("empphone", employee.getEmpphone());
//        oldValues.put("empprofilePhoto", employee.getEmpprofilePhoto());
//        oldValues.put("empisActive", employee.isEmpisActive());
//        oldValues.put("empType", employee.getEmpType());
//        oldValues.put("emplocale", employee.getEmplocale());
//
//        // --- Employee Profile Photo Upload Handling ---
//        String profilePhotoPath = employee.getEmpprofilePhoto(); // Keep existing photo if none provided
//
//        if (empprofilePhotoFile != null && !empprofilePhotoFile.isEmpty()) {
//            // Delete old photo if it exists
//            if (employee.getEmpprofilePhoto() != null && !employee.getEmpprofilePhoto().isEmpty()) {
//                try {
//                    Path oldFilePath = Paths.get(employee.getEmpprofilePhoto()); // old stored path
//                    Files.deleteIfExists(oldFilePath);
//                } catch (IOException e) {
//                    System.err.println("Failed to delete old employee photo: " + e.getMessage());
//                    // Continue upload but log the issue
//                }
//            }
//
//            // Upload new photo
//            try {
//                Path uploadPath = Paths.get(uploadDir);
//                if (!Files.exists(uploadPath)) {
//                    Files.createDirectories(uploadPath);
//                }
//
//                // Generate unique filename
//                String fileName = UUID.randomUUID().toString() + "_" + empprofilePhotoFile.getOriginalFilename();
//                Path filePath = uploadPath.resolve(fileName);
//
//                // Save file
//                Files.write(filePath, empprofilePhotoFile.getBytes());
//
//                // Save full path like company logo
//                profilePhotoPath = filePath.toString();
//
//            } catch (IOException e) {
//                e.printStackTrace();
//                response.put("status", "error");
//                response.put("message", "Failed to upload new employee photo");
//                return response;
//            }
//        }
//
//        employee.setEmpprofilePhoto(profilePhotoPath);
//
//        // --- Employee Update ---
//        employee.setEmpdepartment(department);
//        employee.setEmpName(empName);
//        employee.setEmpdesignation(empdesignation);
//        employee.setEmpphone(empphone);
//        if (emppasswordHash != null && !emppasswordHash.isBlank()) {
//            employee.setEmppasswordHash(passwordencoder.passwordEncoder().encode(emppasswordHash));
//        }
//        employee.setEmpType(empType != null ? empType : employee.getEmpType());
//        employee.setEmplocale(emplocale != null ? emplocale : employee.getEmplocale());
//        employee.setEmpisActive(empisActive);
//        employee.setEmpupdatedOn(currentTime);
//
//        Employee updatedEmployee = emprepo.save(employee);
//
//        // --- Audit Logging ---
//        Map<String, Object> newValues = new HashMap<>();
//        newValues.put("empId", updatedEmployee.getEmpId());
//        newValues.put("empName", updatedEmployee.getEmpName());
//        newValues.put("empdepartmentId", updatedEmployee.getEmpdepartment() != null ? updatedEmployee.getEmpdepartment().getDeptId() : null);
//        newValues.put("empdesignation", updatedEmployee.getEmpdesignation());
//        newValues.put("empphone", updatedEmployee.getEmpphone());
//        newValues.put("empprofilePhoto", updatedEmployee.getEmpprofilePhoto());
//        newValues.put("empisActive", updatedEmployee.isEmpisActive());
//        newValues.put("empType", updatedEmployee.getEmpType());
//        newValues.put("emplocale", updatedEmployee.getEmplocale());
//
//        AuditLog auditLog = new AuditLog();
//        auditLog.setLogactionType("UPDATE");
//        auditLog.setLogaffectedTable("employee");
//        auditLog.setLogrecordId(updatedEmployee.getEmpId());
//        auditLog.setLogchangedBy(empchangedBy);
//        auditLog.setLogchangeDate(currentTime);
//        try {
//            auditLog.setLogoldValue(objectMapper.writeValueAsString(oldValues));
//            auditLog.setLognewValue(objectMapper.writeValueAsString(newValues));
//        } catch (Exception e) {
//            System.err.println("Failed to serialize audit log values: " + e.getMessage());
//        }
//        auditlogrepo.save(auditLog);
//
//        response.put("empId", updatedEmployee.getEmpId());
//        response.put("empName", updatedEmployee.getEmpName());
//        response.put("empemail", updatedEmployee.getEmpemail());
//        response.put("empdesignation", updatedEmployee.getEmpdesignation());
//        response.put("empphone", updatedEmployee.getEmpphone());
//        response.put("empprofilePhoto", updatedEmployee.getEmpprofilePhoto());
//        response.put("empType", updatedEmployee.getEmpType());
//        response.put("emplocale", updatedEmployee.getEmplocale());
//        response.put("empcompanyId", updatedEmployee.getEmpcompany().getCompanyId());
//        response.put("empcompanyName", updatedEmployee.getEmpcompany().getCompanyName());
//        response.put("empdepartmentId", updatedEmployee.getEmpdepartment() != null ? updatedEmployee.getEmpdepartment().getDeptId() : null);
//        response.put("empdepartmentName", updatedEmployee.getEmpdepartment() != null ? updatedEmployee.getEmpdepartment().getDeptName() : null);
//        response.put("status", "success");
//        response.put("message", "Employee updated successfully");
//        return response;
//    }
//
//    /**
//     * Deletes an employee. This is an administrative action.
//     *
//     * @param empId           The ID of the employee to delete.
//     * @param changedByEmpId  The ID of the administrator performing this action.
//     * @return A map containing the status and message of the deletion operation.
//     */
//    public Map<String, Object> deleteEmployee(Long empId, Long changedByEmpId) {
//        LocalDateTime currentTime = LocalDateTime.now();
//        Map<String, Object> response = new HashMap<>();
//
//        // --- Validation ---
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
//        // --- Audit Logging: capture old values before deletion ---
//        Map<String, Object> oldValues = new HashMap<>();
//        oldValues.put("empId", employee.getEmpId());
//        oldValues.put("empName", employee.getEmpName());
//        oldValues.put("empemail", employee.getEmpemail());
//        oldValues.put("empprofilePhoto", employee.getEmpprofilePhoto());
//        oldValues.put("empcompanyId", employee.getEmpcompany() != null ? employee.getEmpcompany().getCompanyId() : null);
//        if (employee.getEmpdepartment() != null) {
//            oldValues.put("empdepartmentId", employee.getEmpdepartment().getDeptId());
//        }
//
//        // --- Delete Profile Photo File ---
//        if (employee.getEmpprofilePhoto() != null && !employee.getEmpprofilePhoto().isEmpty()) {
//            try {
//                Path filePath = Paths.get(uploadDir, employee.getEmpprofilePhoto());
//                Files.deleteIfExists(filePath);
//            } catch (IOException e) {
//                System.err.println("Warning: Failed to delete employee photo file for empId " + empId + ": " + e.getMessage());
//            }
//        }
//
//        // --- Employee Deletion ---
//        emprepo.delete(employee);
//
//        // --- Audit Logging ---
//        AuditLog auditLog = new AuditLog();
//        auditLog.setLogactionType("DELETE");
//        auditLog.setLogaffectedTable("employee");
//        auditLog.setLogrecordId(empId);
//        auditLog.setLogchangedBy(changedBy);
//        auditLog.setLogchangeDate(currentTime);
//        try {
//            auditLog.setLogoldValue(objectMapper.writeValueAsString(oldValues));
//            auditLog.setLognewValue(null);
//        } catch (Exception e) {
//            System.err.println("Failed to serialize audit log old value for deletion: " + e.getMessage());
//        }
//        auditlogrepo.save(auditLog);
//
//        response.put("status", "success");
//        response.put("message", "Employee deleted successfully");
//        return response;
//    }
//    
//    
//
//    // --- New Methods for Employee Details Screen ---
//
//    public Map<String, Object> getEmployeeProfile(Long empId, Long changedByEmpId) {
//        LocalDateTime currentTime = LocalDateTime.now();
//        Map<String, Object> response = new HashMap<>();
//
//        // --- Validation ---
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
//        // --- Audit Logging ---
//        Map<String, Object> auditValues = new HashMap<>();
//        auditValues.put("empId", employee.getEmpId());
//        auditValues.put("action", "VIEW_PROFILE");
//
//        AuditLog auditLog = new AuditLog();
//        auditLog.setLogactionType("SELECT");
//        auditLog.setLogaffectedTable("employee");
//        auditLog.setLogrecordId(empId);
//        auditLog.setLogchangedBy(changedBy);
//        auditLog.setLogchangeDate(currentTime);
//        try {
//            auditLog.setLognewValue(objectMapper.writeValueAsString(auditValues));
//        } catch (Exception e) {
//            System.err.println("Failed to serialize audit log value: " + e.getMessage());
//        }
//        auditlogrepo.save(auditLog);
//
//        // --- Prepare Response ---
//        response.put("empId", employee.getEmpId());
//        response.put("empName", employee.getEmpName());
//        response.put("empdesignation", employee.getEmpdesignation());
//        response.put("empemail", employee.getEmpemail());
//        response.put("empphone", employee.getEmpphone());
//        response.put("empprofilePhoto", employee.getEmpprofilePhoto());
//        response.put("empdateJoined", employee.getEmpdateJoined());
//        response.put("empisOnline", employee.isEmpisOnline());
//        response.put("empisActive", employee.isEmpisActive());
//        response.put("empType", employee.getEmpType());
//        response.put("empcompanyId", employee.getEmpcompany().getCompanyId());
//        response.put("empcompanyName", employee.getEmpcompany().getCompanyName());
//        response.put("empdepartmentId", employee.getEmpdepartment() != null ? employee.getEmpdepartment().getDeptId() : null);
//        response.put("empdepartmentName", employee.getEmpdepartment() != null ? employee.getEmpdepartment().getDeptName() : null);
//        response.put("status", "success");
//        response.put("message", "Employee profile retrieved successfully");
//        return response;
//    }
//
//    public Map<String, Object> getEmployeeTrainings(Long empId, Long changedByEmpId) {
//        LocalDateTime currentTime = LocalDateTime.now();
//        Map<String, Object> response = new HashMap<>();
//
//        // --- Validation ---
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
//        // --- Fetch Trainings ---
//        List<Training> trainings = trainingRepository.findByTrainingemployee_EmpId(empId);
//        List<Map<String, Object>> trainingList = trainings.stream().map(t -> {
//            Map<String, Object> trainingMap = new HashMap<>();
//            trainingMap.put("trainingId", t.getTrainingId());
//            trainingMap.put("courseName", t.getTrainingcourseName());
//            trainingMap.put("provider", t.getTrainingprovider());
//            trainingMap.put("completionDate", t.getTrainingcompletionDate());
//            trainingMap.put("certificateFile", t.getTrainingcertificateFile());
//            trainingMap.put("feedback", t.getTrainingfeedback());
//            trainingMap.put("score", t.getTrainingscore());
//            return trainingMap;
//        }).toList();
//
//        // --- Audit Logging ---
//        Map<String, Object> auditValues = new HashMap<>();
//        auditValues.put("empId", empId);
//        auditValues.put("action", "VIEW_TRAININGS");
//        auditValues.put("trainingCount", trainings.size());
//
//        AuditLog auditLog = new AuditLog();
//        auditLog.setLogactionType("SELECT");
//        auditLog.setLogaffectedTable("training");
//        auditLog.setLogrecordId(empId);
//        auditLog.setLogchangedBy(changedBy);
//        auditLog.setLogchangeDate(currentTime);
//        try {
//            auditLog.setLognewValue(objectMapper.writeValueAsString(auditValues));
//        } catch (Exception e) {
//            System.err.println("Failed to serialize audit log value: " + e.getMessage());
//        }
//        auditlogrepo.save(auditLog);
//
//        // --- Prepare Response ---
//        response.put("trainings", trainingList);
//        response.put("status", "success");
//        response.put("message", "Employee trainings retrieved successfully");
//        return response;
//    }
//
//    public Map<String, Object> getEmployeeKpis(Long empId, Long changedByEmpId, LocalDate startDate, LocalDate endDate) {
//        LocalDateTime currentTime = LocalDateTime.now();
//        Map<String, Object> response = new HashMap<>();
//
//        // --- Validation ---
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
////        // --- Fetch KPIs ---
////        List<EmployeeKpi> kpis = startDate != null && endDate != null
////                ? employeeKpiRepository.findByEmpkpiemployee_EmpIdAndEmpkpiperiodRange(empId, startDate, endDate)
////                : employeeKpiRepository.findByEmpkpiemployee_EmpId(empId);
//        List<EmployeeKpi> kpis = (startDate != null && endDate != null)
//                ? employeeKpiRepository.findByEmpkpiemployee_EmpIdAndEmpkpiperiodRange(empId, startDate, endDate)
//                : employeeKpiRepository.findByEmpkpiemployee_EmpId(empId);
//
//
//        List<Map<String, Object>> kpiList = kpis.stream().map(k -> {
//            Map<String, Object> kpiMap = new HashMap<>();
//            kpiMap.put("empKpiId", k.getEmpkpiId());
//            kpiMap.put("targetValue", k.getEmpkpitargetValue());
//            kpiMap.put("achievedValue", k.getEmpkpiachievedValue());
//            kpiMap.put("periodStart", k.getEmpkpiperiodStart());
//            kpiMap.put("periodEnd", k.getEmpkpiperiodEnd());
//            kpiMap.put("progressPercentage", k.getEmpkpiprogressPercentage());
//            kpiMap.put("lastUpdated", k.getEmpkpilastUpdated());
//            kpiMap.put("status", k.getEmpkpistatus());
//            kpiMap.put("kpiName", k.getEmpkpi().getKpiName());
//            kpiMap.put("kpiCategory", k.getEmpkpi().getKpicategory());
//            kpiMap.put("kpiDescription", k.getEmpkpi().getKpidescription());
//            kpiMap.put("kpiWeightage", k.getEmpkpi().getKpiweightage());
//            return kpiMap;
//        }).toList();
//
//        // --- Audit Logging ---
//        Map<String, Object> auditValues = new HashMap<>();
//        auditValues.put("empId", empId);
//        auditValues.put("action", "VIEW_KPIS");
//        auditValues.put("kpiCount", kpis.size());
//        if (startDate != null && endDate != null) {
//            auditValues.put("startDate", startDate);
//            auditValues.put("endDate", endDate);
//        }
//
//        AuditLog auditLog = new AuditLog();
//        auditLog.setLogactionType("SELECT");
//        auditLog.setLogaffectedTable("employee_kpi");
//        auditLog.setLogrecordId(empId);
//        auditLog.setLogchangedBy(changedBy);
//        auditLog.setLogchangeDate(currentTime);
//        try {
//            auditLog.setLognewValue(objectMapper.writeValueAsString(auditValues));
//        } catch (Exception e) {
//            System.err.println("Failed to serialize audit log value: " + e.getMessage());
//        }
//        auditlogrepo.save(auditLog);
//
//        // --- Prepare Response ---
//        response.put("kpis", kpiList);
//        response.put("status", "success");
//        response.put("message", "Employee KPIs retrieved successfully");
//        return response;
//    }
//
//    public Map<String, Object> getEmployeeLeaveBalances(Long empId, Long changedByEmpId, Integer year) {
//        LocalDateTime currentTime = LocalDateTime.now();
//        Map<String, Object> response = new HashMap<>();
//
//        // --- Validation ---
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
//        // --- Fetch Leave Balances ---
//        List<LeaveBalance> leaveBalances = year != null
//                ? leaveBalanceRepository.findByLeaveemployee_EmpIdAndLeaveyear(empId, year)
//                : leaveBalanceRepository.findByLeaveemployee_EmpId(empId);
//
//        List<Map<String, Object>> balanceList = leaveBalances.stream().map(lb -> {
//            Map<String, Object> balanceMap = new HashMap<>();
//            balanceMap.put("balanceId", lb.getLeavebalanceId());
//            balanceMap.put("leaveType", lb.getLeaveType());
//            balanceMap.put("balance", lb.getLeavebalance());
//            balanceMap.put("accrued", lb.getLeaveaccrued());
//            balanceMap.put("used", lb.getLeaveused());
//            balanceMap.put("year", lb.getLeaveyear());
//            return balanceMap;
//        }).toList();
//
//        // --- Audit Logging ---
//        Map<String, Object> auditValues = new HashMap<>();
//        auditValues.put("empId", empId);
//        auditValues.put("action", "VIEW_LEAVE_BALANCES");
//        auditValues.put("balanceCount", leaveBalances.size());
//        if (year != null) {
//            auditValues.put("year", year);
//        }
//
//        AuditLog auditLog = new AuditLog();
//        auditLog.setLogactionType("SELECT");
//        auditLog.setLogaffectedTable("leave_balance");
//        auditLog.setLogrecordId(empId);
//        auditLog.setLogchangedBy(changedBy);
//        auditLog.setLogchangeDate(currentTime);
//        try {
//            auditLog.setLognewValue(objectMapper.writeValueAsString(auditValues));
//        } catch (Exception e) {
//            System.err.println("Failed to serialize audit log value: " + e.getMessage());
//        }
//        auditlogrepo.save(auditLog);
//
//        // --- Prepare Response ---
//        response.put("leaveBalances", balanceList);
//        response.put("status", "success");
//        response.put("message", "Employee leave balances retrieved successfully");
//        return response;
//    }
//
//    public Map<String, Object> getEmployeeLeaveRequests(Long empId, Long changedByEmpId, LocalDate startDate, LocalDate endDate) {
//        LocalDateTime currentTime = LocalDateTime.now();
//        Map<String, Object> response = new HashMap<>();
//
//        // --- Validation ---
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
//        // --- Fetch Leave Requests ---
//        List<LeaveRequest> leaveRequests = startDate != null && endDate != null
//                ? leaveRequestRepository.findByLeavereqemployee_EmpIdAndDateRange(empId, startDate, endDate)
//                : leaveRequestRepository.findByLeavereqemployee_EmpId(empId);
//
//        List<Map<String, Object>> requestList = leaveRequests.stream().map(lr -> {
//            Map<String, Object> requestMap = new HashMap<>();
//            requestMap.put("leaveId", lr.getLeavereqId());
//            requestMap.put("leaveType", lr.getLeavereqType());
//            requestMap.put("startDate", lr.getLeavereqstartDate());
//            requestMap.put("endDate", lr.getLeavereqendDate());
//            requestMap.put("status", lr.getLeavereqstatus());
//            requestMap.put("appliedOn", lr.getLeavereqappliedOn());
//            requestMap.put("reason", lr.getLeavereqreason());
//            requestMap.put("approvedByName", lr.getLeavereqapprovedBy() != null ? lr.getLeavereqapprovedBy().getEmpName() : null);
//            requestMap.put("approvedOn", lr.getLeavereqapprovedOn());
//            return requestMap;
//        }).toList();
//
//        // --- Audit Logging ---
//        Map<String, Object> auditValues = new HashMap<>();
//        auditValues.put("empId", empId);
//        auditValues.put("action", "VIEW_LEAVE_REQUESTS");
//        auditValues.put("requestCount", leaveRequests.size());
//        if (startDate != null && endDate != null) {
//            auditValues.put("startDate", startDate);
//            auditValues.put("endDate", endDate);
//        }
//
//        AuditLog auditLog = new AuditLog();
//        auditLog.setLogactionType("SELECT");
//        auditLog.setLogaffectedTable("leave_request");
//        auditLog.setLogrecordId(empId);
//        auditLog.setLogchangedBy(changedBy);
//        auditLog.setLogchangeDate(currentTime);
//        try {
//            auditLog.setLognewValue(objectMapper.writeValueAsString(auditValues));
//        } catch (Exception e) {
//            System.err.println("Failed to serialize audit log value: " + e.getMessage());
//        }
//        auditlogrepo.save(auditLog);
//
//        // --- Prepare Response ---
//        response.put("leaveRequests", requestList);
//        response.put("status", "success");
//        response.put("message", "Employee leave requests retrieved successfully");
//        return response;
//    }
//}