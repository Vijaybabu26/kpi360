package com.kpi360.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "audit_log")
public class AuditLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "kpi_360_log_id")
    private Long logId;

    @Column(name = "kpi_360_action_type", nullable = false, length = 50)
    private String logactionType;

    @Column(name = "kpi_360_affected_table", nullable = false, length = 50)
    private String logaffectedTable;

    @Column(name = "kpi_360_record_id", nullable = false)
    private Long logrecordId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "kpi_360_changed_by", nullable = false)
    private Employee logchangedBy;

    @Column(name = "kpi_360_change_date", nullable = false)
    private LocalDateTime logchangeDate = LocalDateTime.now();

    @Column(name = "kpi_360_old_value", columnDefinition = "JSON")
    private String logoldValue;

    @Column(name = "kpi_360_new_value", columnDefinition = "JSON")
    private String lognewValue;

    @Column(name = "kpi_360_client_ip", length = 45)
    private String logclientIp;

	public Long getLogId() {
		return logId;
	}

	public void setLogId(Long logId) {
		this.logId = logId;
	}

	public String getLogactionType() {
		return logactionType;
	}

	public void setLogactionType(String logactionType) {
		this.logactionType = logactionType;
	}

	public String getLogaffectedTable() {
		return logaffectedTable;
	}

	public void setLogaffectedTable(String logaffectedTable) {
		this.logaffectedTable = logaffectedTable;
	}

	public Long getLogrecordId() {
		return logrecordId;
	}

	public void setLogrecordId(Long logrecordId) {
		this.logrecordId = logrecordId;
	}

	public Employee getLogchangedBy() {
		return logchangedBy;
	}

	public void setLogchangedBy(Employee logchangedBy) {
		this.logchangedBy = logchangedBy;
	}

	public LocalDateTime getLogchangeDate() {
		return logchangeDate;
	}

	public void setLogchangeDate(LocalDateTime logchangeDate) {
		this.logchangeDate = logchangeDate;
	}

	public String getLogoldValue() {
		return logoldValue;
	}

	public void setLogoldValue(String logoldValue) {
		this.logoldValue = logoldValue;
	}

	public String getLognewValue() {
		return lognewValue;
	}

	public void setLognewValue(String lognewValue) {
		this.lognewValue = lognewValue;
	}

	public String getLogclientIp() {
		return logclientIp;
	}

	public void setLogclientIp(String logclientIp) {
		this.logclientIp = logclientIp;
	}

	@Override
	public String toString() {
		return "AuditLog [logId=" + logId + ", logactionType=" + logactionType + ", logaffectedTable="
				+ logaffectedTable + ", logrecordId=" + logrecordId + ", logchangedBy=" + logchangedBy
				+ ", logchangeDate=" + logchangeDate + ", logoldValue=" + logoldValue + ", lognewValue=" + lognewValue
				+ ", logclientIp=" + logclientIp + "]";
	}

	public AuditLog(Long logId, String logactionType, String logaffectedTable, Long logrecordId, Employee logchangedBy,
			LocalDateTime logchangeDate, String logoldValue, String lognewValue, String logclientIp) {
		super();
		this.logId = logId;
		this.logactionType = logactionType;
		this.logaffectedTable = logaffectedTable;
		this.logrecordId = logrecordId;
		this.logchangedBy = logchangedBy;
		this.logchangeDate = logchangeDate;
		this.logoldValue = logoldValue;
		this.lognewValue = lognewValue;
		this.logclientIp = logclientIp;
	}

	public AuditLog() {
		super();
		// TODO Auto-generated constructor stub
	}
    
    
}