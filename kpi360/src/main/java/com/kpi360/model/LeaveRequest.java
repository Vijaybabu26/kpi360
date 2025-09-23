package com.kpi360.model;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "leave_request")
public class LeaveRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "kpi_360_leave_id")
    private Long leavereqId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "kpi_360_emp_id", nullable = false)
    private Employee leavereqemployee;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "kpi_360_leave_type_id", nullable = false)
    private LeaveType leaveType;

    @Column(name = "kpi_360_start_date", nullable = false)
    private LocalDate leavereqstartDate;

    @Column(name = "kpi_360_end_date", nullable = false)
    private LocalDate leavereqendDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "kpi_360_status", nullable = false)
    private Status leavereqstatus = Status.PENDING;

    @Column(name = "kpi_360_applied_on", nullable = false)
    private LocalDateTime leavereqappliedOn = LocalDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "kpi_360_approved_by")
    private Employee leavereqapprovedBy;

    @Column(name = "kpi_360_reason", length = 500)
    private String leavereqreason;

    @Column(name = "kpi_360_approved_on")
    private LocalDateTime leavereqapprovedOn;
    
    @Column(name = "kpi_360_leavereq_updated_on")
    private LocalDateTime leaverequpdatedon;

    public enum Status {
        PENDING, APPROVED, REJECTED, CANCELLED
    }

	public Long getLeavereqId() {
		return leavereqId;
	}

	public void setLeavereqId(Long leavereqId) {
		this.leavereqId = leavereqId;
	}

	public Employee getLeavereqemployee() {
		return leavereqemployee;
	}

	public void setLeavereqemployee(Employee leavereqemployee) {
		this.leavereqemployee = leavereqemployee;
	}

	
	public LocalDate getLeavereqstartDate() {
		return leavereqstartDate;
	}

	public void setLeavereqstartDate(LocalDate leavereqstartDate) {
		this.leavereqstartDate = leavereqstartDate;
	}

	public LocalDate getLeavereqendDate() {
		return leavereqendDate;
	}

	public void setLeavereqendDate(LocalDate leavereqendDate) {
		this.leavereqendDate = leavereqendDate;
	}

	public Status getLeavereqstatus() {
		return leavereqstatus;
	}

	public void setLeavereqstatus(Status leavereqstatus) {
		this.leavereqstatus = leavereqstatus;
	}

	public LocalDateTime getLeavereqappliedOn() {
		return leavereqappliedOn;
	}

	public void setLeavereqappliedOn(LocalDateTime leavereqappliedOn) {
		this.leavereqappliedOn = leavereqappliedOn;
	}

	public Employee getLeavereqapprovedBy() {
		return leavereqapprovedBy;
	}

	public void setLeavereqapprovedBy(Employee leavereqapprovedBy) {
		this.leavereqapprovedBy = leavereqapprovedBy;
	}

	public String getLeavereqreason() {
		return leavereqreason;
	}

	public void setLeavereqreason(String leavereqreason) {
		this.leavereqreason = leavereqreason;
	}

	public LocalDateTime getLeavereqapprovedOn() {
		return leavereqapprovedOn;
	}

	public void setLeavereqapprovedOn(LocalDateTime leavereqapprovedOn) {
		this.leavereqapprovedOn = leavereqapprovedOn;
	}

	public LocalDateTime getLeaverequpdatedon() {
		return leaverequpdatedon;
	}

	public void setLeaverequpdatedon(LocalDateTime leaverequpdatedon) {
		this.leaverequpdatedon = leaverequpdatedon;
	}

	

	public LeaveRequest(Long leavereqId, Employee leavereqemployee, LeaveType leaveType, LocalDate leavereqstartDate,
			LocalDate leavereqendDate, Status leavereqstatus, LocalDateTime leavereqappliedOn,
			Employee leavereqapprovedBy, String leavereqreason, LocalDateTime leavereqapprovedOn,
			LocalDateTime leaverequpdatedon) {
		super();
		this.leavereqId = leavereqId;
		this.leavereqemployee = leavereqemployee;
		this.leaveType = leaveType;
		this.leavereqstartDate = leavereqstartDate;
		this.leavereqendDate = leavereqendDate;
		this.leavereqstatus = leavereqstatus;
		this.leavereqappliedOn = leavereqappliedOn;
		this.leavereqapprovedBy = leavereqapprovedBy;
		this.leavereqreason = leavereqreason;
		this.leavereqapprovedOn = leavereqapprovedOn;
		this.leaverequpdatedon = leaverequpdatedon;
	}

	@Override
	public String toString() {
		return "LeaveRequest [leavereqId=" + leavereqId + ", leavereqemployee=" + leavereqemployee + ", leaveType="
				+ leaveType + ", leavereqstartDate=" + leavereqstartDate + ", leavereqendDate=" + leavereqendDate
				+ ", leavereqstatus=" + leavereqstatus + ", leavereqappliedOn=" + leavereqappliedOn
				+ ", leavereqapprovedBy=" + leavereqapprovedBy + ", leavereqreason=" + leavereqreason
				+ ", leavereqapprovedOn=" + leavereqapprovedOn + ", leaverequpdatedon=" + leaverequpdatedon + "]";
	}

	public LeaveType getLeaveType() {
		return leaveType;
	}

	public void setLeaveType(LeaveType leaveType) {
		this.leaveType = leaveType;
	}

	public LeaveRequest() {
		super();
		// TODO Auto-generated constructor stub
	}
	
	
    
	
	
    
    
    
}