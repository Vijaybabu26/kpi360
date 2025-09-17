package com.kpi360.dto;

import com.kpi360.model.Company;
import com.kpi360.model.Employee;

public class CompanyRegistrationRequest {
    private Company company;
    private Employee adminEmployee;

    public Company getCompany() {
        return company;
    }

    public void setCompany(Company company) {
        this.company = company;
    }

    public Employee getAdminEmployee() {
        return adminEmployee;
    }

    public void setAdminEmployee(Employee adminEmployee) {
        this.adminEmployee = adminEmployee;
    }
}
