package com.kpi360.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "kpi_alert")
public class KpiAlert {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "kpi_360_alert_id")
    private Long kpi_360_alertId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "kpi_360_kpi_id", nullable = false)
    private KpiMaster kpiMaster;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "kpi_360_emp_id")
    private Employee kpi_360_employee;

    @Column(name = "kpi_360_threshold_value", nullable = false)
    private Double kpi_360_thresholdValue;

    @Enumerated(EnumType.STRING)
    @Column(name = "kpi_360_alert_type")
    private AlertType kpi_360_alertType = AlertType.IN_APP;
    
    @Column(name = "kpi_360_condition")
    private String alertCondition;

    @Column(name = "kpi_360_is_active", nullable = false)
    private boolean kpi_360_isActive = true;

    @Column(name = "kpi_360_created_on", nullable = false, updatable = false)
    private LocalDateTime kpi_360_createdOn = LocalDateTime.now();

    @Column(name = "kpi_360_last_triggered")
    private LocalDateTime kpi_360_lastTriggered;

    public enum AlertType {
        EMAIL, SMS, IN_APP
    }

	public Long getKpi_360_alertId() {
		return kpi_360_alertId;
	}

	public void setKpi_360_alertId(Long kpi_360_alertId) {
		this.kpi_360_alertId = kpi_360_alertId;
	}

	

	public KpiMaster getKpiMaster() {
		return kpiMaster;
	}

	public void setKpiMaster(KpiMaster kpiMaster) {
		this.kpiMaster = kpiMaster;
	}

	public Employee getKpi_360_employee() {
		return kpi_360_employee;
	}

	public void setKpi_360_employee(Employee kpi_360_employee) {
		this.kpi_360_employee = kpi_360_employee;
	}

	public Double getKpi_360_thresholdValue() {
		return kpi_360_thresholdValue;
	}

	public void setKpi_360_thresholdValue(Double kpi_360_thresholdValue) {
		this.kpi_360_thresholdValue = kpi_360_thresholdValue;
	}

	public AlertType getKpi_360_alertType() {
		return kpi_360_alertType;
	}

	public void setKpi_360_alertType(AlertType kpi_360_alertType) {
		this.kpi_360_alertType = kpi_360_alertType;
	}

	public boolean isKpi_360_isActive() {
		return kpi_360_isActive;
	}

	public void setKpi_360_isActive(boolean kpi_360_isActive) {
		this.kpi_360_isActive = kpi_360_isActive;
	}

	public LocalDateTime getKpi_360_createdOn() {
		return kpi_360_createdOn;
	}

	public void setKpi_360_createdOn(LocalDateTime kpi_360_createdOn) {
		this.kpi_360_createdOn = kpi_360_createdOn;
	}

	public LocalDateTime getKpi_360_lastTriggered() {
		return kpi_360_lastTriggered;
	}

	public void setKpi_360_lastTriggered(LocalDateTime kpi_360_lastTriggered) {
		this.kpi_360_lastTriggered = kpi_360_lastTriggered;
	}

	
	

	public KpiAlert(Long kpi_360_alertId, KpiMaster kpiMaster, Employee kpi_360_employee, Double kpi_360_thresholdValue,
			AlertType kpi_360_alertType, String alertCondition, boolean kpi_360_isActive,
			LocalDateTime kpi_360_createdOn, LocalDateTime kpi_360_lastTriggered) {
		super();
		this.kpi_360_alertId = kpi_360_alertId;
		this.kpiMaster = kpiMaster;
		this.kpi_360_employee = kpi_360_employee;
		this.kpi_360_thresholdValue = kpi_360_thresholdValue;
		this.kpi_360_alertType = kpi_360_alertType;
		this.alertCondition = alertCondition;
		this.kpi_360_isActive = kpi_360_isActive;
		this.kpi_360_createdOn = kpi_360_createdOn;
		this.kpi_360_lastTriggered = kpi_360_lastTriggered;
	}

	@Override
	public String toString() {
		return "KpiAlert [kpi_360_alertId=" + kpi_360_alertId + ", kpiMaster=" + kpiMaster + ", kpi_360_employee="
				+ kpi_360_employee + ", kpi_360_thresholdValue=" + kpi_360_thresholdValue + ", kpi_360_alertType="
				+ kpi_360_alertType + ", alertCondition=" + alertCondition + ", kpi_360_isActive=" + kpi_360_isActive
				+ ", kpi_360_createdOn=" + kpi_360_createdOn + ", kpi_360_lastTriggered=" + kpi_360_lastTriggered + "]";
	}

	public String getAlertCondition() {
		return alertCondition;
	}

	public void setAlertCondition(String alertCondition) {
		this.alertCondition = alertCondition;
	}

	public KpiAlert() {
		super();
		// TODO Auto-generated constructor stub
	}

    
}