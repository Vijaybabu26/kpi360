package com.kpi360.dto;

import java.time.LocalDate;

public class EmployeeKpiDetailDTO {
    private Long kpiId;
    private String kpiName;
    private Double targetValue;
    private Double achievedValue;
    private Double progress;
    private LocalDate periodStart;
    private LocalDate periodEnd;
    private String status;
	public Long getKpiId() {
		return kpiId;
	}
	public void setKpiId(Long kpiId) {
		this.kpiId = kpiId;
	}
	public String getKpiName() {
		return kpiName;
	}
	public void setKpiName(String kpiName) {
		this.kpiName = kpiName;
	}
	public Double getTargetValue() {
		return targetValue;
	}
	public void setTargetValue(Double targetValue) {
		this.targetValue = targetValue;
	}
	public Double getAchievedValue() {
		return achievedValue;
	}
	public void setAchievedValue(Double achievedValue) {
		this.achievedValue = achievedValue;
	}
	public Double getProgress() {
		return progress;
	}
	public void setProgress(Double progress) {
		this.progress = progress;
	}
	public LocalDate getPeriodStart() {
		return periodStart;
	}
	public void setPeriodStart(LocalDate periodStart) {
		this.periodStart = periodStart;
	}
	public LocalDate getPeriodEnd() {
		return periodEnd;
	}
	public void setPeriodEnd(LocalDate periodEnd) {
		this.periodEnd = periodEnd;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}


    
}
