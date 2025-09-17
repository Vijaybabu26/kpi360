package com.kpi360.service;

import com.kpi360.model.AuditLog;
import com.kpi360.model.Company;
import com.kpi360.model.Department;
import com.kpi360.model.Employee;
import com.kpi360.repository.AuditLogRepository;
import com.kpi360.repository.CompanyRepository;
import com.kpi360.repository.DepartmentRepository;
import com.kpi360.repository.EmployeeRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class DepartmentService {

    @Autowired
    private DepartmentRepository deptrepo;

    @Autowired
    private CompanyRepository cmprepo;

    @Autowired
    private EmployeeRepository emprepo;

    @Autowired
    private AuditLogRepository auditlogrepo;

    @Autowired
    private ObjectMapper objectMapper;

    public Department getDepartmentById(Long deptId) {
        return deptrepo.findByDeptId(deptId).orElse(null);
    }

    public Map<String, Object> createDepartment(
            Long deptcompanyId,
            String deptName,
            Long deptHeadId,
            String deptdescription,
            Long changedByEmpId
    ) {
        LocalDateTime currentTime = LocalDateTime.now();
        Map<String, Object> response = new HashMap<>();

        // Validate company
        Optional<Company> companyOptional = cmprepo.findById(deptcompanyId);
        if (!companyOptional.isPresent()) {
            response.put("status", "error");
            response.put("message", "Company not found");
            return response;
        }
        Company company = companyOptional.get();

        // Validate changedBy employee
        Optional<Employee> changedByOptional = emprepo.findById(changedByEmpId);
        if (!changedByOptional.isPresent()) {
            response.put("status", "error");
            response.put("message", "Employee not found");
            return response;
        }
        Employee changedBy = changedByOptional.get();

        // Validate department head (if provided)
        Employee deptHead = null;
        if (deptHeadId != null) {
            Optional<Employee> headOptional = emprepo.findById(deptHeadId);
            if (!headOptional.isPresent()) {
                response.put("status", "error");
                response.put("message", "Department head employee not found");
                return response;
            }
            deptHead = headOptional.get();
        }

        Optional<Department> existingDept = deptrepo.findByDeptNameAndDeptcompany(deptName, company);
        if (existingDept.isPresent()) {
            response.put("status", "error");
            response.put("message", "Department name already exists for this company");
            return response;
        }

        // Create department
        Department department = new Department();
        department.setDeptcompany(company);
        department.setDeptName(deptName);
        department.setDeptHead(deptHead);
        department.setDeptdescription(deptdescription);
        department.setDeptcreatedOn(currentTime);
        department.setDeptupdatedOn(currentTime);

        deptrepo.save(department);

        // Audit log
        Map<String, Object> newValues = new HashMap<>();
        newValues.put("deptName", department.getDeptName());
        newValues.put("deptHeadId", department.getDeptHead() != null ? department.getDeptHead().getEmpId() : null);
        newValues.put("deptdescription", department.getDeptdescription());

        AuditLog auditLog = new AuditLog();
        auditLog.setLogactionType("INSERT");
        auditLog.setLogaffectedTable("department");
        auditLog.setLogrecordId(department.getDeptId());
        auditLog.setLogchangedBy(changedBy);
        auditLog.setLogchangeDate(currentTime);
        auditLog.setLogoldValue(null);
        try {
            auditLog.setLognewValue(objectMapper.writeValueAsString(newValues));
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "Failed to serialize audit log values");
            return response;
        }
        auditlogrepo.save(auditLog);

        // Prepare response with all fields
        response.put("deptId", department.getDeptId());
        response.put("deptcompanyId", department.getDeptcompany() != null ? department.getDeptcompany().getCompanyId() : null);
        response.put("deptName", department.getDeptName());
        response.put("deptHeadId", department.getDeptHead() != null ? department.getDeptHead().getEmpId() : null);
        response.put("deptdescription", department.getDeptdescription());
        response.put("deptcreatedOn", department.getDeptcreatedOn());
        response.put("deptupdatedOn", department.getDeptupdatedOn());
        response.put("status", "success");
        response.put("message", "Department created successfully");

        return response;
    }

    public List<Department> listDepartments(Long companyId, String searchKeyword) {
        List<Department> departments = new ArrayList<>();

        if (companyId != null) {
            Optional<Company> companyOptional = cmprepo.findById(companyId);
            if (!companyOptional.isPresent()) {
                return departments; // Return empty list if company not found
            }
            Company company = companyOptional.get();
            departments = deptrepo.findByDeptcompany(company);
        } else {
            departments = deptrepo.findAll();
        }

        // Apply search filter if keyword is provided
        if (searchKeyword != null && !searchKeyword.isBlank()) {
            List<Department> byName = deptrepo.findByDeptNameContainingIgnoreCase(searchKeyword);
            List<Department> byDescription = deptrepo.findByDeptdescriptionContainingIgnoreCase(searchKeyword);
            departments = departments.stream()
                    .filter(dept -> byName.contains(dept) || byDescription.contains(dept))
                    .distinct()
                    .collect(Collectors.toList());
        }

        return departments;
    }

    public Map<String, Object> updateDepartment(
            Long deptId,
            String deptName,
            Long deptHeadId,
            String deptdescription,
            Long changedByEmpId
    ) {
        LocalDateTime currentTime = LocalDateTime.now();
        Map<String, Object> response = new HashMap<>();

        Optional<Department> deptOptional = deptrepo.findByDeptId(deptId);
        if (!deptOptional.isPresent()) {
            response.put("status", "error");
            response.put("message", "Department not found");
            return response;
        }
        Department department = deptOptional.get();

        Optional<Employee> changedByOptional = emprepo.findById(changedByEmpId);
        if (!changedByOptional.isPresent()) {
            response.put("status", "error");
            response.put("message", "Employee not found");
            return response;
        }
        Employee changedBy = changedByOptional.get();

        Employee deptHead = department.getDeptHead();
        if (deptHeadId != null) {
            Optional<Employee> headOptional = emprepo.findById(deptHeadId);
            if (!headOptional.isPresent()) {
                response.put("status", "error");
                response.put("message", "Department head employee not found");
                return response;
            }
            deptHead = headOptional.get();
        }

        // Check for unique department name within company
        if (!deptName.equals(department.getDeptName())) {
            Optional<Department> existingDept = deptrepo.findByDeptNameAndDeptcompany(deptName, department.getDeptcompany());
            if (existingDept.isPresent()) {
                response.put("status", "error");
                response.put("message", "Department name already exists for this company");
                return response;
            }
        }

        // Capture old values
        Map<String, Object> oldValues = new HashMap<>();
        oldValues.put("deptName", department.getDeptName());
        oldValues.put("deptHeadId", department.getDeptHead() != null ? department.getDeptHead().getEmpId() : null);
        oldValues.put("deptdescription", department.getDeptdescription());

        // Update fields
        department.setDeptName(deptName);
        department.setDeptHead(deptHead);
        department.setDeptdescription(deptdescription != null ? deptdescription : department.getDeptdescription());
        department.setDeptupdatedOn(currentTime);

        deptrepo.save(department);

        // Capture new values
        Map<String, Object> newValues = new HashMap<>();
        newValues.put("deptName", department.getDeptName());
        newValues.put("deptHeadId", department.getDeptHead() != null ? department.getDeptHead().getEmpId() : null);
        newValues.put("deptdescription", department.getDeptdescription());

        // Audit log
        AuditLog auditLog = new AuditLog();
        auditLog.setLogactionType("UPDATE");
        auditLog.setLogaffectedTable("department");
        auditLog.setLogrecordId(department.getDeptId());
        auditLog.setLogchangedBy(changedBy);
        auditLog.setLogchangeDate(currentTime);
        try {
            auditLog.setLogoldValue(objectMapper.writeValueAsString(oldValues));
            auditLog.setLognewValue(objectMapper.writeValueAsString(newValues));
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "Failed to serialize audit log values");
            return response;
        }
        auditlogrepo.save(auditLog);

        // Prepare response with all fields
        response.put("deptId", department.getDeptId());
        response.put("deptcompanyId", department.getDeptcompany() != null ? department.getDeptcompany().getCompanyId() : null);
        response.put("deptName", department.getDeptName());
        response.put("deptHeadId", department.getDeptHead() != null ? department.getDeptHead().getEmpId() : null);
        response.put("deptdescription", department.getDeptdescription());
        response.put("deptcreatedOn", department.getDeptcreatedOn());
        response.put("deptupdatedOn", department.getDeptupdatedOn());
        response.put("status", "success");
        response.put("message", "Department updated successfully");

        return response;
    }

    public Map<String, Object> deleteDepartment(Long deptId, Long changedByEmpId) {
        LocalDateTime currentTime = LocalDateTime.now();
        Map<String, Object> response = new HashMap<>();

        Optional<Department> deptOptional = deptrepo.findByDeptId(deptId);
        if (!deptOptional.isPresent()) {
            response.put("status", "error");
            response.put("message", "Department not found");
            return response;
        }
        Department department = deptOptional.get();

        Optional<Employee> changedByOptional = emprepo.findById(changedByEmpId);
        if (!changedByOptional.isPresent()) {
            response.put("status", "error");
            response.put("message", "Employee not found");
            return response;
        }
        Employee changedBy = changedByOptional.get();

        // Check if department has associated employees
        if (emprepo.findByempdepartment(department) != null) {
            response.put("status", "error");
            response.put("message", "Cannot delete department with associated employees");
            return response;
        }

        // Capture old values for audit log
        Map<String, Object> oldValues = new HashMap<>();
        oldValues.put("deptName", department.getDeptName());
        oldValues.put("deptHeadId", department.getDeptHead() != null ? department.getDeptHead().getEmpId() : null);
        oldValues.put("deptdescription", department.getDeptdescription());

        // Delete department
        deptrepo.delete(department);

        // Audit log
        AuditLog auditLog = new AuditLog();
        auditLog.setLogactionType("DELETE");
        auditLog.setLogaffectedTable("department");
        auditLog.setLogrecordId(deptId);
        auditLog.setLogchangedBy(changedBy);
        auditLog.setLogchangeDate(currentTime);
        try {
            auditLog.setLogoldValue(objectMapper.writeValueAsString(oldValues));
            auditLog.setLognewValue(null);
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "Failed to serialize audit log values");
            return response;
        }
        auditlogrepo.save(auditLog);

        response.put("status", "success");
        response.put("message", "Department deleted successfully");

        return response;
    }
}