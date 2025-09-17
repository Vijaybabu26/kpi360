package com.kpi360.model;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "leave_balance")
public class LeaveBalance {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "kpi_360_balance_id")
    private Long leavebalanceId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "kpi_360_emp_id", nullable = false)
    private Employee leaveemployee;

    @Enumerated(EnumType.STRING)
    @Column(name = "kpi_360_leave_type", nullable = false)
    private LeaveType leaveType;

    @Column(name = "kpi_360_balance", nullable = false)
    private Double leavebalance;

    @Column(name = "kpi_360_accrued")
    private Double leaveaccrued;

    @Column(name = "kpi_360_used")
    private Double leaveused;

    @Column(name = "kpi_360_year", nullable = false)
    private Integer leaveyear;

    @Column(name = "kpi_360_last_updated")
    private LocalDateTime leavelastUpdated = LocalDateTime.now();

    public enum LeaveType {
        ANNUAL, SICK, CASUAL, MATERNITY, PATERNITY
    }

	public Long getLeavebalanceId() {
		return leavebalanceId;
	}

	public void setLeavebalanceId(Long leavebalanceId) {
		this.leavebalanceId = leavebalanceId;
	}

	public Employee getLeaveemployee() {
		return leaveemployee;
	}

	public void setLeaveemployee(Employee leaveemployee) {
		this.leaveemployee = leaveemployee;
	}

	public LeaveType getLeaveType() {
		return leaveType;
	}

	public void setLeaveType(LeaveType leaveType) {
		this.leaveType = leaveType;
	}

	public Double getLeavebalance() {
		return leavebalance;
	}

	public void setLeavebalance(Double leavebalance) {
		this.leavebalance = leavebalance;
	}

	public Double getLeaveaccrued() {
		return leaveaccrued;
	}

	public void setLeaveaccrued(Double leaveaccrued) {
		this.leaveaccrued = leaveaccrued;
	}

	public Double getLeaveused() {
		return leaveused;
	}

	public void setLeaveused(Double leaveused) {
		this.leaveused = leaveused;
	}

	public Integer getLeaveyear() {
		return leaveyear;
	}

	public void setLeaveyear(Integer leaveyear) {
		this.leaveyear = leaveyear;
	}

	public LocalDateTime getLeavelastUpdated() {
		return leavelastUpdated;
	}

	public void setLeavelastUpdated(LocalDateTime leavelastUpdated) {
		this.leavelastUpdated = leavelastUpdated;
	}

	@Override
	public String toString() {
		return "LeaveBalance [leavebalanceId=" + leavebalanceId + ", leaveemployee=" + leaveemployee + ", leaveType="
				+ leaveType + ", leavebalance=" + leavebalance + ", leaveaccrued=" + leaveaccrued + ", leaveused="
				+ leaveused + ", leaveyear=" + leaveyear + ", leavelastUpdated=" + leavelastUpdated + "]";
	}

	public LeaveBalance(Long leavebalanceId, Employee leaveemployee, LeaveType leaveType, Double leavebalance,
			Double leaveaccrued, Double leaveused, Integer leaveyear, LocalDateTime leavelastUpdated) {
		super();
		this.leavebalanceId = leavebalanceId;
		this.leaveemployee = leaveemployee;
		this.leaveType = leaveType;
		this.leavebalance = leavebalance;
		this.leaveaccrued = leaveaccrued;
		this.leaveused = leaveused;
		this.leaveyear = leaveyear;
		this.leavelastUpdated = leavelastUpdated;
	}

	public LeaveBalance() {
		super();
		// TODO Auto-generated constructor stub
	}    
    
}