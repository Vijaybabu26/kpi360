package com.kpi360.model;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "kpi_360_employee_training")
public class EmployeeTraining {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "kpi_360_emp_training_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "kpi_360_emp_id", nullable = false)
    private Employee employee;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "kpi_360_training_id", nullable = false)
    private Training training;

    @Column(name = "kpi_360_assigned_date", nullable = false)
    private LocalDate assignedDate = LocalDate.now();

    @Column(name = "kpi_360_due_date")
    private LocalDate dueDate;

    @Column(name = "kpi_360_completion_date")
    private LocalDate completionDate;

    @Column(name = "kpi_360_certificate_file")
    private String certificateFile;

    @Column(name = "kpi_360_feedback", length = 500)
    private String feedback;

    @Column(name = "kpi_360_score")
    private Double score;

    @Column(name = "kpi_360_is_verified")
    private boolean isVerified = false;

    @Enumerated(EnumType.STRING)
    @Column(name = "kpi_360_status", nullable = false)
    private Status status = Status.ASSIGNED;

    public enum Status {
        ASSIGNED, IN_PROGRESS, COMPLETED
    }

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Employee getEmployee() {
		return employee;
	}

	public void setEmployee(Employee employee) {
		this.employee = employee;
	}

	public Training getTraining() {
		return training;
	}

	public void setTraining(Training training) {
		this.training = training;
	}

	public LocalDate getAssignedDate() {
		return assignedDate;
	}

	public void setAssignedDate(LocalDate assignedDate) {
		this.assignedDate = assignedDate;
	}

	public LocalDate getDueDate() {
		return dueDate;
	}

	public void setDueDate(LocalDate dueDate) {
		this.dueDate = dueDate;
	}

	public LocalDate getCompletionDate() {
		return completionDate;
	}

	public void setCompletionDate(LocalDate completionDate) {
		this.completionDate = completionDate;
	}

	public String getCertificateFile() {
		return certificateFile;
	}

	public void setCertificateFile(String certificateFile) {
		this.certificateFile = certificateFile;
	}

	public String getFeedback() {
		return feedback;
	}

	public void setFeedback(String feedback) {
		this.feedback = feedback;
	}

	public Double getScore() {
		return score;
	}

	public void setScore(Double score) {
		this.score = score;
	}

	public boolean isVerified() {
		return isVerified;
	}

	public void setVerified(boolean isVerified) {
		this.isVerified = isVerified;
	}

	public Status getStatus() {
		return status;
	}

	public void setStatus(Status status) {
		this.status = status;
	}

	@Override
	public String toString() {
		return "EmployeeTraining [id=" + id + ", employee=" + employee + ", training=" + training + ", assignedDate="
				+ assignedDate + ", dueDate=" + dueDate + ", completionDate=" + completionDate + ", certificateFile="
				+ certificateFile + ", feedback=" + feedback + ", score=" + score + ", isVerified=" + isVerified
				+ ", status=" + status + "]";
	}

	public EmployeeTraining(Long id, Employee employee, Training training, LocalDate assignedDate, LocalDate dueDate,
			LocalDate completionDate, String certificateFile, String feedback, Double score, boolean isVerified,
			Status status) {
		super();
		this.id = id;
		this.employee = employee;
		this.training = training;
		this.assignedDate = assignedDate;
		this.dueDate = dueDate;
		this.completionDate = completionDate;
		this.certificateFile = certificateFile;
		this.feedback = feedback;
		this.score = score;
		this.isVerified = isVerified;
		this.status = status;
	}

	public EmployeeTraining() {
		super();
		// TODO Auto-generated constructor stub
	}
    
    
}
