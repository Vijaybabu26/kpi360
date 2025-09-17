package com.kpi360.service;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kpi360.config.SecurityConfig;
import com.kpi360.model.AuditLog;
import com.kpi360.model.AuthSession;
import com.kpi360.model.Company;
import com.kpi360.model.Department;
import com.kpi360.model.Employee;
import com.kpi360.model.EmployeeRole;
import com.kpi360.model.EmployeeRoleId;
import com.kpi360.model.LeaveBalance;
import com.kpi360.model.LeaveBalance.LeaveType;
import com.kpi360.model.Role;
import com.kpi360.repository.AuditLogRepository;
import com.kpi360.repository.AuthSessionRepository;
import com.kpi360.repository.CompanyRepository;
import com.kpi360.repository.DepartmentRepository;
import com.kpi360.repository.EmployeeRepository;
import com.kpi360.repository.EmployeeRoleRepository;
import com.kpi360.repository.LeaveBalanceRepository;
import com.kpi360.repository.RoleRepository;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.IOException;
import jakarta.transaction.Transactional;

@Service
public class CompanyService {
    
    @Autowired
    CompanyRepository cmprepo;
    
    @Autowired
    EmployeeRepository emprepo;
    
    @Autowired
    RoleRepository rolerepo;
    
    @Autowired
    EmployeeRoleRepository emprolerepo;
    
    @Autowired
    LeaveBalanceRepository leavebalrepo;
    
    @Autowired
    AuditLogRepository auditlogrepo;
    
    @Autowired
    DepartmentRepository deptrepo;
    
    @Autowired
    SecurityConfig passwordencoder;

    @Autowired
    AuthSessionRepository authSessionRepository;
    
    @Value("${jwt.secret}")
    private String SECRET_KEY;
    
    private final long ACCESS_TOKEN_EXPIRATION = 3600000; // 1 hour
    private final long REFRESH_TOKEN_EXPIRATION = 604800000; // 7 days
    
    @Autowired
    private ObjectMapper objectMapper;

    public Map<String, Object> registercompany(
            Company company,
            Employee employee,
            Role role,
            EmployeeRole emprole,
            LeaveBalance leavebalance,
            AuditLog auditlog,
            Department department
    ) {
        LocalDateTime currentTime = LocalDateTime.now();
        Map<String, Object> response = new HashMap<>();

        // 1. Save Company
        company.setCompanyisActive(true);
        company.setCompanycreatedOn(currentTime);
        company.setCompanyupdatedOn(currentTime);
        cmprepo.save(company);

        // 2. Save Admin Employee
        employee.setEmpcompany(company);
        employee.setEmpdesignation("Company Admin");
        employee.setEmpisActive(true);
        employee.setEmpdateJoined(currentTime.toLocalDate());
        employee.setEmplastLogin(currentTime);
        employee.setEmpcreatedOn(currentTime);
        employee.setEmpupdatedOn(currentTime);
        employee.setEmppasswordHash(passwordencoder.passwordEncoder().encode(employee.getEmppasswordHash()));
        emprepo.save(employee);

        // 3. Dynamic Role Creation
        String[][] defaultRoles = {
            {"ADMIN", "Company Administrator with full access", "true"},
            {"MANAGER", "Department Manager role", "false"},
            {"EMPLOYEE", "General employee role", "false"}
        };

        Role adminRole = null;
        for (String[] r : defaultRoles) {
            String roleName = r[0];
            String description = r[1];
            boolean isAdmin = Boolean.parseBoolean(r[2]);

            Role newRole = new Role();
            newRole.setRolecompany(company);
            newRole.setRoleName(roleName);
            newRole.setRoledescription(description);
            newRole.setRoleisAdmin(isAdmin);
            newRole.setRolecreatedOn(currentTime);
            newRole.setRoleupdatedOn(currentTime);
            rolerepo.save(newRole);

            if ("ADMIN".equals(roleName)) {
                adminRole = newRole;
            }
        }

        // 4. Assign Admin Role to Employee
        emprole.setRoleemployee(employee);
        emprole.setRole(adminRole);
        emprole.setRoleassignedOn(currentTime);
        emprole.setId(new EmployeeRoleId(employee.getEmpId(), adminRole.getRoleId()));
        emprolerepo.save(emprole);

        // 5. Initialize Leave Balances
        int currentYear = currentTime.getYear();
        LeaveBalance annualLeave = new LeaveBalance(null, employee, LeaveType.ANNUAL, 20.0, 20.0, 0.0, currentYear, currentTime);
        LeaveBalance sickLeave = new LeaveBalance(null, employee, LeaveType.SICK, 10.0, 10.0, 0.0, currentYear, currentTime);
        LeaveBalance casualLeave = new LeaveBalance(null, employee, LeaveType.CASUAL, 5.0, 5.0, 0.0, currentYear, currentTime);
        leavebalrepo.saveAll(Arrays.asList(annualLeave, sickLeave, casualLeave));

        // 6. Dynamic Departments
        String[][] defaultDepartments = {
            {"HR", "Human Resources"},
            {"Finance", "Finance Department"},
            {"IT", "IT Department"}
        };

        Department hrDept = department;
        if (hrDept.getDeptName() == null) {
            hrDept.setDeptName(defaultDepartments[0][0]);
            hrDept.setDeptdescription(defaultDepartments[0][1]);
            hrDept.setDeptcompany(company);
            hrDept.setDeptHead(employee);
            hrDept.setDeptcreatedOn(currentTime);
            hrDept.setDeptupdatedOn(currentTime);
        }
        deptrepo.save(hrDept);

        for (int i = 1; i < defaultDepartments.length; i++) {
            Department dept = new Department();
            dept.setDeptcompany(company);
            dept.setDeptName(defaultDepartments[i][0]);
            dept.setDeptdescription(defaultDepartments[i][1]);
            dept.setDeptcreatedOn(currentTime);
            dept.setDeptupdatedOn(currentTime);
            deptrepo.save(dept);
        }

        // 7. Audit Log
        auditlog.setLogactionType("INSERT");
        auditlog.setLogaffectedTable("company");
        auditlog.setLogrecordId(company.getCompanyId());
        auditlog.setLogchangedBy(employee);
        auditlog.setLogchangeDate(currentTime);
        auditlog.setLogoldValue(null);
        auditlog.setLognewValue("{\"company_name\":\"" + company.getCompanyName() + "\",\"company_domain\":\"" + company.getCompanyDomain() + "\"}");
        auditlogrepo.save(auditlog);

        // 8. Prepare JSON response
        response.put("companyId", company.getCompanyId());
        response.put("companyName", company.getCompanyName());
        response.put("adminId", employee.getEmpId());
        response.put("adminName", employee.getEmpName());
        response.put("adminEmail", employee.getEmpemail());
        response.put("roles", Arrays.asList("ADMIN", "MANAGER", "EMPLOYEE"));
        response.put("departments", Arrays.asList("HR", "Finance", "IT"));
        response.put("status", "success");
        response.put("message", "Company registered successfully");

        return response;
    }

    @Transactional
    public Map<String, Object> authenticate(String email, String password, String deviceInfo, String ipAddress) {
        Map<String, Object> response = new HashMap<>();
        LocalDateTime currentTime = LocalDateTime.now();

        try {
            // Find employee by email
            Employee employee = emprepo.findByEmpemail(email)
                    .orElseThrow(() -> new RuntimeException("Employee not found"));

            // Verify password
            if (!passwordencoder.passwordEncoder().matches(password, employee.getEmppasswordHash())) {
                logAudit(employee, "LOGIN_FAILED", "employee", employee.getEmpId(), currentTime, null, "{\"email\":\"" + email + "\", \"action\":\"LOGIN_FAILED\"}");
                throw new RuntimeException("Invalid password");
            }

            // Get roles
            List<Role> roles = emprolerepo.findByRoleemployee_EmpId(employee.getEmpId())
                    .stream()
                    .map(EmployeeRole::getRole)
                    .collect(Collectors.toList());
            List<String> roleNames = roles.stream().map(Role::getRoleName).collect(Collectors.toList());

            // Generate tokens
            String accessToken = generateJwtToken(employee, roleNames, ACCESS_TOKEN_EXPIRATION);
            String refreshToken = generateJwtToken(employee, roleNames, REFRESH_TOKEN_EXPIRATION);

            // Update or create access session
            Optional<AuthSession> existingAccessSession = authSessionRepository.findByAuthemployee_EmpIdAndAuthtokenType(employee.getEmpId(), "ACCESS");
            AuthSession accessSession;
            if (existingAccessSession.isPresent()) {
                accessSession = existingAccessSession.get();
                accessSession.setAuthtoken(accessToken);
                accessSession.setAuthcreatedOn(currentTime);
                accessSession.setAuthexpiresOn(currentTime.plusSeconds(ACCESS_TOKEN_EXPIRATION / 1000));
                accessSession.setAuthlastAccessed(currentTime);
                accessSession.setAuthisActive(true);
                accessSession.setAuthdeviceInfo(deviceInfo);
                accessSession.setAuthipAddress(ipAddress);
            } else {
                accessSession = new AuthSession(
                        null, employee, accessToken, deviceInfo, ipAddress,
                        currentTime.plusSeconds(ACCESS_TOKEN_EXPIRATION / 1000), currentTime, true, "ACCESS", currentTime
                );
            }

            // Update or create refresh session
            Optional<AuthSession> existingRefreshSession = authSessionRepository.findByAuthemployee_EmpIdAndAuthtokenType(employee.getEmpId(), "REFRESH");
            AuthSession refreshSession;
            if (existingRefreshSession.isPresent()) {
                refreshSession = existingRefreshSession.get();
                refreshSession.setAuthtoken(refreshToken);
                refreshSession.setAuthcreatedOn(currentTime);
                refreshSession.setAuthexpiresOn(currentTime.plusSeconds(REFRESH_TOKEN_EXPIRATION / 1000));
                refreshSession.setAuthlastAccessed(currentTime);
                refreshSession.setAuthisActive(true);
                refreshSession.setAuthdeviceInfo(deviceInfo);
                refreshSession.setAuthipAddress(ipAddress);
            } else {
                refreshSession = new AuthSession(
                        null, employee, refreshToken, deviceInfo, ipAddress,
                        currentTime.plusSeconds(REFRESH_TOKEN_EXPIRATION / 1000), currentTime, true, "REFRESH", currentTime
                );
            }

            // Save both sessions
            authSessionRepository.saveAll(Arrays.asList(accessSession, refreshSession));

            // Log successful login
            logAudit(employee, "LOGIN_SUCCESS", "employee", employee.getEmpId(), currentTime, null, "{\"email\":\"" + email + "\", \"action\":\"LOGIN_SUCCESS\"}");

            // Update employee
            employee.setEmplastLogin(currentTime);
            employee.setEmpisOnline(true);
            emprepo.save(employee);

            // Prepare response
            response.put("status", "success");
            response.put("message", "Login successful");
            response.put("accessToken", accessToken);
            response.put("refreshToken", refreshToken);
            response.put("empId", employee.getEmpId());
            response.put("empName", employee.getEmpName());
            response.put("email", employee.getEmpemail());
            response.put("companyId", employee.getEmpcompany().getCompanyId());
            response.put("companyName", employee.getEmpcompany().getCompanyName());
            response.put("roles", roleNames);

            return response;
        } catch (Exception e) {
            logAudit(null, "LOGIN_ERROR", "auth_session", null, currentTime, null, "{\"email\":\"" + email + "\", \"error\":\"" + e.getMessage() + "\"}");
            throw new RuntimeException("Login failed: " + e.getMessage());
        }
    }

    @Transactional
    public Map<String, Object> refreshAccessToken(String refreshToken, String deviceInfo, String ipAddress) {
        Map<String, Object> response = new HashMap<>();
        LocalDateTime currentTime = LocalDateTime.now();

        try {
            // 1. Verify JWT format and signature first
            Claims claims;
            try {
                claims = Jwts.parser()
                        .setSigningKey(SECRET_KEY)
                        .parseClaimsJws(refreshToken)
                        .getBody();
            } catch (JwtException ex) {
                throw new RuntimeException("Invalid refresh token: " + ex.getMessage());
            }

            String email = claims.getSubject();

            // 2. Find refresh token session in DB
            AuthSession session = authSessionRepository.findByAuthtoken(refreshToken)
                    .orElseThrow(() -> new RuntimeException("Refresh token not found in session"));

            // 3. Validate session info
            if (!"REFRESH".equals(session.getAuthtokenType())
                    || !session.isAuthisActive()
                    || session.getAuthexpiresOn().isBefore(currentTime)) {
                session.setAuthisActive(false);
                authSessionRepository.save(session);

                logAudit(session.getAuthemployee(), "REFRESH_FAILED", "auth_session",
                        session.getAuthsessionId(), currentTime, null, "{\"action\":\"REFRESH_FAILED\"}");
                throw new RuntimeException("Refresh token expired or inactive");
            }

            Employee employee = session.getAuthemployee();

            // 4. Get roles
            List<Role> roles = emprolerepo.findByRoleemployee_EmpId(employee.getEmpId())
                    .stream()
                    .map(EmployeeRole::getRole)
                    .collect(Collectors.toList());
            List<String> roleNames = roles.stream().map(Role::getRoleName).collect(Collectors.toList());

            // 5. Generate new access token
            String newAccessToken = generateJwtToken(employee, roleNames, ACCESS_TOKEN_EXPIRATION);

            // 6. Update refresh session metadata
            session.setAuthlastAccessed(currentTime);
            session.setAuthdeviceInfo(deviceInfo);
            session.setAuthipAddress(ipAddress);

            // 7. Update/create access session
            Optional<AuthSession> existingAccessSession = authSessionRepository
                    .findByAuthemployee_EmpIdAndAuthtokenType(employee.getEmpId(), "ACCESS");

            AuthSession accessSession;
            if (existingAccessSession.isPresent()) {
                accessSession = existingAccessSession.get();
                accessSession.setAuthtoken(newAccessToken);
                accessSession.setAuthcreatedOn(currentTime);
                accessSession.setAuthexpiresOn(currentTime.plusSeconds(ACCESS_TOKEN_EXPIRATION / 1000));
                accessSession.setAuthlastAccessed(currentTime);
                accessSession.setAuthisActive(true);
                accessSession.setAuthdeviceInfo(deviceInfo);
                accessSession.setAuthipAddress(ipAddress);
            } else {
                accessSession = new AuthSession(
                        null, employee, newAccessToken, deviceInfo, ipAddress,
                        currentTime.plusSeconds(ACCESS_TOKEN_EXPIRATION / 1000), currentTime,
                        true, "ACCESS", currentTime
                );
            }

            // 8. Save both sessions
            authSessionRepository.saveAll(Arrays.asList(accessSession, session));

            // 9. Audit log
            logAudit(employee, "REFRESH_SUCCESS", "auth_session",
                    session.getAuthsessionId(), currentTime, null, "{\"action\":\"REFRESH_SUCCESS\"}");

            // 10. Build response
            response.put("status", "success");
            response.put("message", "Access token refreshed");
            response.put("accessToken", newAccessToken);
            response.put("refreshToken", refreshToken); // reuse same refresh token
            response.put("empId", employee.getEmpId());
            response.put("empName", employee.getEmpName());
            response.put("email", employee.getEmpemail());
            response.put("companyId", employee.getEmpcompany().getCompanyId());
            response.put("companyName", employee.getEmpcompany().getCompanyName());
            response.put("roles", roleNames);

            return response;

        } catch (Exception e) {
            logAudit(null, "REFRESH_ERROR", "auth_session", null, currentTime, null,
                    "{\"error\":\"" + e.getMessage() + "\"}");
            throw new RuntimeException("Refresh failed: " + e.getMessage());
        }
    }


    private String generateJwtToken(Employee employee, List<String> roles, long expiration) {
        return Jwts.builder()
                .setSubject(employee.getEmpemail())
                .claim("empId", employee.getEmpId())
                .claim("companyId", employee.getEmpcompany().getCompanyId())
                .claim("roles", roles)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(SignatureAlgorithm.HS256, SECRET_KEY)
                .compact();
    }

    private void logAudit(Employee employee, String actionType, String affectedTable, Long recordId, 
            LocalDateTime currentTime, String oldValue, String newValue) {
        AuditLog auditLog = new AuditLog();
        auditLog.setLogactionType(actionType);
        auditLog.setLogaffectedTable(affectedTable);
        auditLog.setLogrecordId(recordId);
        auditLog.setLogchangedBy(employee);
        auditLog.setLogchangeDate(currentTime);
        auditLog.setLogoldValue(oldValue);
        auditLog.setLognewValue(newValue);
        auditlogrepo.save(auditLog);
    }

    @Transactional
    public Map<String, Object> logout(String refreshToken, String deviceInfo, String ipAddress) {
        Map<String, Object> response = new HashMap<>();
        LocalDateTime currentTime = LocalDateTime.now();

        try {
            // 1. Find refresh session
            AuthSession refreshSession = authSessionRepository.findByAuthtoken(refreshToken)
                    .orElseThrow(() -> new RuntimeException("Invalid refresh token"));

            Employee employee = refreshSession.getAuthemployee();

            // 2. Deactivate refresh session
            refreshSession.setAuthisActive(false);
            refreshSession.setAuthlastAccessed(currentTime);
            refreshSession.setAuthdeviceInfo(deviceInfo);
            refreshSession.setAuthipAddress(ipAddress);

            // 3. Deactivate access session also
            Optional<AuthSession> accessSessionOpt = authSessionRepository
                    .findByAuthemployee_EmpIdAndAuthtokenType(employee.getEmpId(), "ACCESS");
            accessSessionOpt.ifPresent(accessSession -> {
                accessSession.setAuthisActive(false);
                accessSession.setAuthlastAccessed(currentTime);
                accessSession.setAuthdeviceInfo(deviceInfo);
                accessSession.setAuthipAddress(ipAddress);
                authSessionRepository.save(accessSession);
            });

            // Save refresh session
            authSessionRepository.save(refreshSession);

            // 4. Update employee online status
            employee.setEmpisOnline(false);
            emprepo.save(employee);

            // 5. Audit log
            logAudit(employee, "LOGOUT", "auth_session", refreshSession.getAuthsessionId(),
                    currentTime, null, "{\"action\":\"LOGOUT\"}");

            // 6. Response
            response.put("status", "success");
            response.put("message", "Logout successful");
            response.put("empId", employee.getEmpId());
            response.put("email", employee.getEmpemail());

            return response;

        } catch (Exception e) {
            logAudit(null, "LOGOUT_ERROR", "auth_session", null, currentTime, null,
                    "{\"error\":\"" + e.getMessage() + "\"}");
            throw new RuntimeException("Logout failed: " + e.getMessage());
        }
    }
    
    
    @Value("${upload.dir.company.logos}")
    private String uploadDir;

    public Company getCompanyById(Long companyId) {
        return cmprepo.findById(companyId).orElse(null);
    }

    public Map<String, Object> updateCompany(
            Long companyId,
            String companyName,
            String companyDomain,
            String companyIndustry,
            MultipartFile companyLogoFile,
            Boolean companyIsActive,
            String companyTimezone,
            String companyCountry,
            String companySubscriptionPlan,
            Long changedByEmpId
    ) {
        LocalDateTime currentTime = LocalDateTime.now();
        Map<String, Object> response = new HashMap<>();

        // Validate company existence
        Optional<Company> companyOptional = cmprepo.findById(companyId);
        if (companyOptional.isEmpty()) {
            response.put("status", "error");
            response.put("message", "Company not found");
            return response;
        }
        Company company = companyOptional.get();

        // Validate changedBy employee
        Optional<Employee> changedByOptional = emprepo.findById(changedByEmpId);
        if (changedByOptional.isEmpty()) {
            response.put("status", "error");
            response.put("message", "Employee not found");
            return response;
        }
        Employee changedBy = changedByOptional.get();

        // Validate unique companyName
        if (!companyName.equals(company.getCompanyName()) && cmprepo.existsByCompanyName(companyName)) {
            response.put("status", "error");
            response.put("message", "Company name already exists");
            return response;
        }

        // Validate unique companyDomain (if provided)
        if (companyDomain != null && !companyDomain.equals(company.getCompanyDomain()) && cmprepo.existsByCompanyDomain(companyDomain)) {
            response.put("status", "error");
            response.put("message", "Company domain already exists");
            return response;
        }

        // Capture old values
        Map<String, Object> oldValues = new HashMap<>();
        oldValues.put("companyName", company.getCompanyName());
        oldValues.put("companyDomain", company.getCompanyDomain());
        oldValues.put("companyIndustry", company.getCompanyindustry());
        oldValues.put("companyLogo", company.getCompanyLogo());
        oldValues.put("companyIsActive", company.isCompanyisActive());
        oldValues.put("companyTimezone", company.getCompanytimezone());
        oldValues.put("companyCountry", company.getCompanycountry());
        oldValues.put("companySubscriptionPlan", company.getCompanysubscriptionPlan() != null ? company.getCompanysubscriptionPlan().toString() : null);

        // Update fields
        company.setCompanyName(companyName);
        company.setCompanyDomain(companyDomain != null ? companyDomain : company.getCompanyDomain());
        company.setCompanyindustry(companyIndustry != null ? companyIndustry : company.getCompanyindustry());

        // Handle file upload for companyLogo
        String companyLogoPath = company.getCompanyLogo();
        if (companyLogoFile != null && !companyLogoFile.isEmpty()) {
            try {
                // Create upload directory if it doesn't exist
                Path uploadPath = Paths.get(uploadDir);
                if (!Files.exists(uploadPath)) {
                    Files.createDirectories(uploadPath);
                }

                // Generate unique filename
                String fileName = UUID.randomUUID().toString() + "_" + companyLogoFile.getOriginalFilename();
                Path filePath = uploadPath.resolve(fileName);
                Files.write(filePath, companyLogoFile.getBytes());
                companyLogoPath = filePath.toString();
            } catch (Exception e) {
                e.printStackTrace();
                response.put("status", "error");
                response.put("message", "Failed to upload company logo");
                return response;
            }
        }
        company.setCompanyLogo(companyLogoPath);

        // Update other fields
        company.setCompanyisActive(companyIsActive != null ? companyIsActive : company.isCompanyisActive());
        company.setCompanytimezone(companyTimezone != null ? companyTimezone : company.getCompanytimezone());
        company.setCompanycountry(companyCountry != null ? companyCountry : company.getCompanycountry());

        // Update subscriptionPlan
        if (companySubscriptionPlan != null && !companySubscriptionPlan.isBlank()) {
            try {
                company.setCompanysubscriptionPlan(Company.SubscriptionPlan.valueOf(companySubscriptionPlan));
            } catch (IllegalArgumentException e) {
                response.put("status", "error");
                response.put("message", "Invalid subscription plan");
                return response;
            }
        }

        company.setCompanyupdatedOn(currentTime);
        cmprepo.save(company);

        // Capture new values
        Map<String, Object> newValues = new HashMap<>();
        newValues.put("companyId", company.getCompanyId());
        newValues.put("companyName", company.getCompanyName());
        newValues.put("companyDomain", company.getCompanyDomain());
        newValues.put("companyIndustry", company.getCompanyindustry());
        newValues.put("companyLogo", company.getCompanyLogo());
        newValues.put("companyIsActive", company.isCompanyisActive());
        newValues.put("companyCreatedOn", company.getCompanycreatedOn());
        newValues.put("companyUpdatedOn", company.getCompanyupdatedOn());
        newValues.put("companyTimezone", company.getCompanytimezone());
        newValues.put("companyCountry", company.getCompanycountry());
        newValues.put("companySubscriptionPlan", company.getCompanysubscriptionPlan() != null ? company.getCompanysubscriptionPlan().toString() : null);

        // Audit log
        AuditLog auditLog = new AuditLog();
        auditLog.setLogactionType("UPDATE");
        auditLog.setLogaffectedTable("company");
        auditLog.setLogrecordId(company.getCompanyId());
        auditLog.setLogchangedBy(changedBy);
        auditLog.setLogchangeDate(currentTime);
        try {
            auditLog.setLogoldValue(objectMapper.writeValueAsString(oldValues));
            auditLog.setLognewValue(objectMapper.writeValueAsString(newValues));
        } catch (Exception e) {
            e.printStackTrace();
            response.put("status", "error");
            response.put("message", "Failed to serialize audit log values");
            return response;
        }
        auditlogrepo.save(auditLog);

        // Prepare final response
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
        response.put("message", "Company updated successfully");

        return response;
    }

    
    
    
}