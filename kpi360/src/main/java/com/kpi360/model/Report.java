package com.kpi360.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "report")
public class Report {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "kpi_360_report_id")
    private Long kpi_360_reportId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "kpi_360_company_id", nullable = false)
    private Company kpi_360_company;

    @Column(name = "kpi_360_report_name", length = 200)
    private String kpi_360_reportName;

    @Enumerated(EnumType.STRING)
    @Column(name = "kpi_360_report_type")
    private ReportType kpi_360_reportType;

    @Column(name = "kpi_360_generated_on")
    private LocalDateTime kpi_360_generatedOn = LocalDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "kpi_360_generated_by")
    private Employee kpi_360_generatedBy;

    @Column(name = "kpi_360_file_path", length = 500)
    private String kpi_360_filePath;

    @Enumerated(EnumType.STRING)
    @Column(name = "kpi_360_status")
    private Status kpi_360_status = Status.GENERATED;

    @Column(name = "kpi_360_parameters", columnDefinition = "JSON")
    private String kpi_360_parameters;

    @Column(name = "kpi_360_created_on", nullable = false, updatable = false)
    private LocalDateTime kpi_360_createdOn = LocalDateTime.now();

    public enum ReportType {
        DAILY, WEEKLY, MONTHLY, CUSTOM
    }

    public enum Status {
        GENERATED, ERROR, PROCESSING
    }

	public Long getKpi_360_reportId() {
		return kpi_360_reportId;
	}

	public void setKpi_360_reportId(Long kpi_360_reportId) {
		this.kpi_360_reportId = kpi_360_reportId;
	}

	public Company getKpi_360_company() {
		return kpi_360_company;
	}

	public void setKpi_360_company(Company kpi_360_company) {
		this.kpi_360_company = kpi_360_company;
	}

	public String getKpi_360_reportName() {
		return kpi_360_reportName;
	}

	public void setKpi_360_reportName(String kpi_360_reportName) {
		this.kpi_360_reportName = kpi_360_reportName;
	}

	public ReportType getKpi_360_reportType() {
		return kpi_360_reportType;
	}

	public void setKpi_360_reportType(ReportType kpi_360_reportType) {
		this.kpi_360_reportType = kpi_360_reportType;
	}

	public LocalDateTime getKpi_360_generatedOn() {
		return kpi_360_generatedOn;
	}

	public void setKpi_360_generatedOn(LocalDateTime kpi_360_generatedOn) {
		this.kpi_360_generatedOn = kpi_360_generatedOn;
	}

	public Employee getKpi_360_generatedBy() {
		return kpi_360_generatedBy;
	}

	public void setKpi_360_generatedBy(Employee kpi_360_generatedBy) {
		this.kpi_360_generatedBy = kpi_360_generatedBy;
	}

	public String getKpi_360_filePath() {
		return kpi_360_filePath;
	}

	public void setKpi_360_filePath(String kpi_360_filePath) {
		this.kpi_360_filePath = kpi_360_filePath;
	}

	public Status getKpi_360_status() {
		return kpi_360_status;
	}

	public void setKpi_360_status(Status kpi_360_status) {
		this.kpi_360_status = kpi_360_status;
	}

	public String getKpi_360_parameters() {
		return kpi_360_parameters;
	}

	public void setKpi_360_parameters(String kpi_360_parameters) {
		this.kpi_360_parameters = kpi_360_parameters;
	}

	public LocalDateTime getKpi_360_createdOn() {
		return kpi_360_createdOn;
	}

	public void setKpi_360_createdOn(LocalDateTime kpi_360_createdOn) {
		this.kpi_360_createdOn = kpi_360_createdOn;
	}

	@Override
	public String toString() {
		return "Report [kpi_360_reportId=" + kpi_360_reportId + ", kpi_360_company=" + kpi_360_company
				+ ", kpi_360_reportName=" + kpi_360_reportName + ", kpi_360_reportType=" + kpi_360_reportType
				+ ", kpi_360_generatedOn=" + kpi_360_generatedOn + ", kpi_360_generatedBy=" + kpi_360_generatedBy
				+ ", kpi_360_filePath=" + kpi_360_filePath + ", kpi_360_status=" + kpi_360_status
				+ ", kpi_360_parameters=" + kpi_360_parameters + ", kpi_360_createdOn=" + kpi_360_createdOn + "]";
	}

	public Report(Long kpi_360_reportId, Company kpi_360_company, String kpi_360_reportName,
			ReportType kpi_360_reportType, LocalDateTime kpi_360_generatedOn, Employee kpi_360_generatedBy,
			String kpi_360_filePath, Status kpi_360_status, String kpi_360_parameters,
			LocalDateTime kpi_360_createdOn) {
		super();
		this.kpi_360_reportId = kpi_360_reportId;
		this.kpi_360_company = kpi_360_company;
		this.kpi_360_reportName = kpi_360_reportName;
		this.kpi_360_reportType = kpi_360_reportType;
		this.kpi_360_generatedOn = kpi_360_generatedOn;
		this.kpi_360_generatedBy = kpi_360_generatedBy;
		this.kpi_360_filePath = kpi_360_filePath;
		this.kpi_360_status = kpi_360_status;
		this.kpi_360_parameters = kpi_360_parameters;
		this.kpi_360_createdOn = kpi_360_createdOn;
	}

	public Report() {
		super();
		// TODO Auto-generated constructor stub
	}

    
}