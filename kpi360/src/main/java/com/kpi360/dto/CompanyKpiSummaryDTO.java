package com.kpi360.dto;

import java.util.List;

public class CompanyKpiSummaryDTO {
    private Long companyId;
    private String companyName;
    private int totalKpis;
    private int activeKpis;
    private Double averageProgress;
    private List<EmployeeKpiSummaryDTO> employees;
	public Long getCompanyId() {
		return companyId;
	}
	public void setCompanyId(Long companyId) {
		this.companyId = companyId;
	}
	public String getCompanyName() {
		return companyName;
	}
	public void setCompanyName(String companyName) {
		this.companyName = companyName;
	}
	public int getTotalKpis() {
		return totalKpis;
	}
	public void setTotalKpis(int totalKpis) {
		this.totalKpis = totalKpis;
	}
	public int getActiveKpis() {
		return activeKpis;
	}
	public void setActiveKpis(int activeKpis) {
		this.activeKpis = activeKpis;
	}
	public Double getAverageProgress() {
		return averageProgress;
	}
	public void setAverageProgress(Double averageProgress) {
		this.averageProgress = averageProgress;
	}
	public List<EmployeeKpiSummaryDTO> getEmployees() {
		return employees;
	}
	public void setEmployees(List<EmployeeKpiSummaryDTO> employees) {
		this.employees = employees;
	}

    
}