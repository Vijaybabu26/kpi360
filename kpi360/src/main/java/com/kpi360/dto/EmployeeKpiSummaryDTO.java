package com.kpi360.dto;

import java.util.List;

public class EmployeeKpiSummaryDTO {
    private Long empId;
    private String empName;
    private int totalAssigned;
    private int completed;
    private int pending;
    private Double averageProgress;
    private List<EmployeeKpiDetailDTO> kpis;
	public Long getEmpId() {
		return empId;
	}
	public void setEmpId(Long empId) {
		this.empId = empId;
	}
	public String getEmpName() {
		return empName;
	}
	public void setEmpName(String empName) {
		this.empName = empName;
	}
	public int getTotalAssigned() {
		return totalAssigned;
	}
	public void setTotalAssigned(int totalAssigned) {
		this.totalAssigned = totalAssigned;
	}
	public int getCompleted() {
		return completed;
	}
	public void setCompleted(int completed) {
		this.completed = completed;
	}
	public int getPending() {
		return pending;
	}
	public void setPending(int pending) {
		this.pending = pending;
	}
	public Double getAverageProgress() {
		return averageProgress;
	}
	public void setAverageProgress(Double averageProgress) {
		this.averageProgress = averageProgress;
	}
	public List<EmployeeKpiDetailDTO> getKpis() {
		return kpis;
	}
	public void setKpis(List<EmployeeKpiDetailDTO> kpis) {
		this.kpis = kpis;
	}


    
}