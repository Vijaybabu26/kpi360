package com.kpi360.dto;

import com.kpi360.model.Employee;

public class EmployeeUpdateRequest {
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