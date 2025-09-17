package com.kpi360.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "kpi_comment")
public class KpiComment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "kpi_360_comment_id")
    private Long kpi_360_commentId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "kpi_360_emp_kpi_id", nullable = false)
    private EmployeeKpi kpi_360_employeeKpi;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "kpi_360_emp_id", nullable = false)
    private Employee kpi_360_employee;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "kpi_360_parent_comment_id")
    private KpiComment kpi_360_parentComment;

    @Column(name = "kpi_360_comment_text", columnDefinition = "TEXT")
    private String kpi_360_commentText;

    @Column(name = "kpi_360_created_on", nullable = false, updatable = false)
    private LocalDateTime kpi_360_createdOn = LocalDateTime.now();

    @Column(name = "kpi_360_updated_on")
    private LocalDateTime kpi_360_updatedOn = LocalDateTime.now();

    @Column(name = "kpi_360_is_edited", nullable = false)
    private boolean kpi_360_isEdited = false;

	public Long getKpi_360_commentId() {
		return kpi_360_commentId;
	}

	public void setKpi_360_commentId(Long kpi_360_commentId) {
		this.kpi_360_commentId = kpi_360_commentId;
	}

	public EmployeeKpi getKpi_360_employeeKpi() {
		return kpi_360_employeeKpi;
	}

	public void setKpi_360_employeeKpi(EmployeeKpi kpi_360_employeeKpi) {
		this.kpi_360_employeeKpi = kpi_360_employeeKpi;
	}

	public Employee getKpi_360_employee() {
		return kpi_360_employee;
	}

	public void setKpi_360_employee(Employee kpi_360_employee) {
		this.kpi_360_employee = kpi_360_employee;
	}

	public KpiComment getKpi_360_parentComment() {
		return kpi_360_parentComment;
	}

	public void setKpi_360_parentComment(KpiComment kpi_360_parentComment) {
		this.kpi_360_parentComment = kpi_360_parentComment;
	}

	public String getKpi_360_commentText() {
		return kpi_360_commentText;
	}

	public void setKpi_360_commentText(String kpi_360_commentText) {
		this.kpi_360_commentText = kpi_360_commentText;
	}

	public LocalDateTime getKpi_360_createdOn() {
		return kpi_360_createdOn;
	}

	public void setKpi_360_createdOn(LocalDateTime kpi_360_createdOn) {
		this.kpi_360_createdOn = kpi_360_createdOn;
	}

	public LocalDateTime getKpi_360_updatedOn() {
		return kpi_360_updatedOn;
	}

	public void setKpi_360_updatedOn(LocalDateTime kpi_360_updatedOn) {
		this.kpi_360_updatedOn = kpi_360_updatedOn;
	}

	public boolean isKpi_360_isEdited() {
		return kpi_360_isEdited;
	}

	public void setKpi_360_isEdited(boolean kpi_360_isEdited) {
		this.kpi_360_isEdited = kpi_360_isEdited;
	}

	@Override
	public String toString() {
		return "KpiComment [kpi_360_commentId=" + kpi_360_commentId + ", kpi_360_employeeKpi=" + kpi_360_employeeKpi
				+ ", kpi_360_employee=" + kpi_360_employee + ", kpi_360_parentComment=" + kpi_360_parentComment
				+ ", kpi_360_commentText=" + kpi_360_commentText + ", kpi_360_createdOn=" + kpi_360_createdOn
				+ ", kpi_360_updatedOn=" + kpi_360_updatedOn + ", kpi_360_isEdited=" + kpi_360_isEdited + "]";
	}

	public KpiComment(Long kpi_360_commentId, EmployeeKpi kpi_360_employeeKpi, Employee kpi_360_employee,
			KpiComment kpi_360_parentComment, String kpi_360_commentText, LocalDateTime kpi_360_createdOn,
			LocalDateTime kpi_360_updatedOn, boolean kpi_360_isEdited) {
		super();
		this.kpi_360_commentId = kpi_360_commentId;
		this.kpi_360_employeeKpi = kpi_360_employeeKpi;
		this.kpi_360_employee = kpi_360_employee;
		this.kpi_360_parentComment = kpi_360_parentComment;
		this.kpi_360_commentText = kpi_360_commentText;
		this.kpi_360_createdOn = kpi_360_createdOn;
		this.kpi_360_updatedOn = kpi_360_updatedOn;
		this.kpi_360_isEdited = kpi_360_isEdited;
	}

	public KpiComment() {
		super();
		// TODO Auto-generated constructor stub
	}

    
}