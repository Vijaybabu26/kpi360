package com.kpi360.controller;

import com.kpi360.model.Department;
import com.kpi360.model.Employee;
import com.kpi360.service.DepartmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/department")
public class DepartmentController {

    @Autowired
    private DepartmentService departmentService;

    // Create department
    @PostMapping
    public ResponseEntity<Map<String, Object>> createDepartment(
            @RequestBody DepartmentCreateRequest request,
            @RequestParam Long changedByEmpId) {
        try {
            if (request == null || request.getDeptName() == null || request.getDeptName().isBlank()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("status", "error", "message", "Department name is required"));
            }
            if (request.getDeptcompanyId() == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("status", "error", "message", "Company ID is required"));
            }

            Map<String, Object> response = departmentService.createDepartment(
                    request.getDeptcompanyId(),
                    request.getDeptName(),
                    request.getDeptHeadId(),
                    request.getDeptdescription(),
                    changedByEmpId
            );

            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("status", "error", "message", "Failed to create department", "error", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> listDepartments(
            @RequestParam(required = false) Long companyId,
            @RequestParam(required = false) String searchKeyword) {
        try {
            List<Department> departments = departmentService.listDepartments(companyId, searchKeyword);
            List<Map<String, Object>> departmentList = departments.stream().map(department -> {
                Map<String, Object> deptMap = new HashMap<>();
                deptMap.put("deptId", department.getDeptId());
                deptMap.put("deptcompanyId", department.getDeptcompany() != null ? department.getDeptcompany().getCompanyId() : null);
                deptMap.put("deptName", department.getDeptName());
                deptMap.put("deptdescription", department.getDeptdescription());
                deptMap.put("deptcreatedOn", department.getDeptcreatedOn());
                deptMap.put("deptupdatedOn", department.getDeptupdatedOn());

                // Corrected: Map the entire deptHead Employee object
                Employee deptHead = department.getDeptHead();
                if (deptHead != null) {
                    Map<String, Object> deptHeadMap = new HashMap<>();
                    deptHeadMap.put("empId", deptHead.getEmpId());
                    deptHeadMap.put("empName", deptHead.getEmpName());
                    deptHeadMap.put("empemail", deptHead.getEmpemail());
                    deptHeadMap.put("empphoto", deptHead.getEmpprofilePhoto());
                    deptHeadMap.put("empdesignation", deptHead.getEmpdesignation());
                    deptMap.put("deptHead", deptHeadMap); // Put the entire employee map here
                } else {
                    deptMap.put("deptHead", null);
                }

                return deptMap;
            }).collect(Collectors.toList());

            Map<String, Object> response = new HashMap<>();
            response.put("departments", departmentList);
            response.put("status", "success");
            response.put("message", "Departments retrieved successfully");

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("status", "error", "message", "Failed to retrieve departments", "error", e.getMessage()));
        }
    }

    // View department (existing)
    @GetMapping("/{deptId}")
    public ResponseEntity<Map<String, Object>> getDepartment(@PathVariable Long deptId) {
        try {
            Department department = departmentService.getDepartmentById(deptId);
            if (department == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("status", "error", "message", "Department not found"));
            }

            Map<String, Object> response = new HashMap<>();
            response.put("deptId", department.getDeptId());
            response.put("deptcompanyId", department.getDeptcompany() != null ? department.getDeptcompany().getCompanyId() : null);
            response.put("deptName", department.getDeptName());
            response.put("deptHeadId", department.getDeptHead() != null ? department.getDeptHead().getEmpId() : null);
            response.put("deptdescription", department.getDeptdescription());
            response.put("deptcreatedOn", department.getDeptcreatedOn());
            response.put("deptupdatedOn", department.getDeptupdatedOn());
            response.put("status", "success");
            response.put("message", "Department retrieved successfully");

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("status", "error", "message", "Failed to retrieve department", "error", e.getMessage()));
        }
    }

    // Edit department (existing)
    @PutMapping("/{deptId}")
    public ResponseEntity<Map<String, Object>> updateDepartment(
            @PathVariable Long deptId,
            @RequestBody DepartmentUpdateRequest request,
            @RequestParam Long changedByEmpId) {
        try {
            if (request == null || request.getDeptName() == null || request.getDeptName().isBlank()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("status", "error", "message", "Department name is required"));
            }

            Map<String, Object> response = departmentService.updateDepartment(
                    deptId,
                    request.getDeptName(),
                    request.getDeptHeadId(),
                    request.getDeptdescription(),
                    changedByEmpId
            );

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("status", "error", "message", "Failed to update department", "error", e.getMessage()));
        }
    }

    // Delete department
    @DeleteMapping("/{deptId}")
    public ResponseEntity<Map<String, Object>> deleteDepartment(
            @PathVariable Long deptId,
            @RequestParam Long changedByEmpId) {
        try {
            Map<String, Object> response = departmentService.deleteDepartment(deptId, changedByEmpId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("status", "error", "message", "Failed to delete department", "error", e.getMessage()));
        }
    }

    // DTO for create request
    public static class DepartmentCreateRequest {
        private Long deptcompanyId;
        private String deptName;
        private Long deptHeadId;
        private String deptdescription;

        public Long getDeptcompanyId() { return deptcompanyId; }
        public void setDeptcompanyId(Long deptcompanyId) { this.deptcompanyId = deptcompanyId; }
        public String getDeptName() { return deptName; }
        public void setDeptName(String deptName) { this.deptName = deptName; }
        public Long getDeptHeadId() { return deptHeadId; }
        public void setDeptHeadId(Long deptHeadId) { this.deptHeadId = deptHeadId; }
        public String getDeptdescription() { return deptdescription; }
        public void setDeptdescription(String deptdescription) { this.deptdescription = deptdescription; }
    }

    // DTO for update request (existing)
    public static class DepartmentUpdateRequest {
        private String deptName;
        private Long deptHeadId;
        private String deptdescription;

        public String getDeptName() { return deptName; }
        public void setDeptName(String deptName) { this.deptName = deptName; }
        public Long getDeptHeadId() { return deptHeadId; }
        public void setDeptHeadId(Long deptHeadId) { this.deptHeadId = deptHeadId; }
        public String getDeptdescription() { return deptdescription; }
        public void setDeptdescription(String deptdescription) { this.deptdescription = deptdescription; }
    }
}