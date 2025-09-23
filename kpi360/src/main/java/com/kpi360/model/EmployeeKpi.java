package com.kpi360.model;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "employee_kpi")
public class EmployeeKpi {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "kpi_360_emp_kpi_id")
    private Long empkpiId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "kpi_360_emp_id", nullable = false)
    private Employee empkpiemployee;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "kpi_360_kpi_id", nullable = false)
    private KpiMaster empkpi;

    @Column(name = "kpi_360_target_value", nullable = false)
    private Double empkpitargetValue;

    @Column(name = "kpi_360_achieved_value")
    private Double empkpiachievedValue = 0.0;

    @Column(name = "kpi_360_period_start")
    private LocalDate empkpiperiodStart;

    @Column(name = "kpi_360_period_end")
    private LocalDate empkpiperiodEnd;

    @Column(name = "kpi_360_progress_percentage", insertable = false, updatable = false)
    private Double empkpiprogressPercentage;

    @Column(name = "kpi_360_last_updated")
    private LocalDateTime empkpilastUpdated = LocalDateTime.now();

    @Enumerated(EnumType.STRING)
    @Column(name = "kpi_360_status")
    private Status empkpistatus = Status.NOT_STARTED;

    public enum Status {
        NOT_STARTED, IN_PROGRESS, COMPLETED, OVERDUE
    }
    
    
    
	



	public EmployeeKpi(Long empkpiId, Employee empkpiemployee, KpiMaster empkpi, Double empkpitargetValue,
			Double empkpiachievedValue, LocalDate empkpiperiodStart, LocalDate empkpiperiodEnd,
			Double empkpiprogressPercentage, LocalDateTime empkpilastUpdated, Status empkpistatus) {
		super();
		this.empkpiId = empkpiId;
		this.empkpiemployee = empkpiemployee;
		this.empkpi = empkpi;
		this.empkpitargetValue = empkpitargetValue;
		this.empkpiachievedValue = empkpiachievedValue;
		this.empkpiperiodStart = empkpiperiodStart;
		this.empkpiperiodEnd = empkpiperiodEnd;
		this.empkpiprogressPercentage = empkpiprogressPercentage;
		this.empkpilastUpdated = empkpilastUpdated;
		this.empkpistatus = empkpistatus;
	}



	@Override
	public String toString() {
		return "EmployeeKpi [empkpiId=" + empkpiId + ", empkpiemployee=" + empkpiemployee + ", empkpi=" + empkpi
				+ ", empkpitargetValue=" + empkpitargetValue + ", empkpiachievedValue=" + empkpiachievedValue
				+ ", empkpiperiodStart=" + empkpiperiodStart + ", empkpiperiodEnd=" + empkpiperiodEnd
				+ ", empkpiprogressPercentage=" + empkpiprogressPercentage + ", empkpilastUpdated=" + empkpilastUpdated
				+ ", empkpistatus=" + empkpistatus + "]";
	}




	public EmployeeKpi() {
		super();
		// TODO Auto-generated constructor stub
	}



	public Long getEmpkpiId() {
		return empkpiId;
	}



	public void setEmpkpiId(Long empkpiId) {
		this.empkpiId = empkpiId;
	}



	public Employee getEmpkpiemployee() {
		return empkpiemployee;
	}



	public void setEmpkpiemployee(Employee empkpiemployee) {
		this.empkpiemployee = empkpiemployee;
	}



	public KpiMaster getEmpkpi() {
		return empkpi;
	}



	public void setEmpkpi(KpiMaster empkpi) {
		this.empkpi = empkpi;
	}



	public Double getEmpkpitargetValue() {
		return empkpitargetValue;
	}



	public void setEmpkpitargetValue(Double empkpitargetValue) {
		this.empkpitargetValue = empkpitargetValue;
	}



	public Double getEmpkpiachievedValue() {
		return empkpiachievedValue;
	}



	public void setEmpkpiachievedValue(Double empkpiachievedValue) {
		this.empkpiachievedValue = empkpiachievedValue;
	}



	public LocalDate getEmpkpiperiodStart() {
		return empkpiperiodStart;
	}



	public void setEmpkpiperiodStart(LocalDate empkpiperiodStart) {
		this.empkpiperiodStart = empkpiperiodStart;
	}



	public LocalDate getEmpkpiperiodEnd() {
		return empkpiperiodEnd;
	}



	public void setEmpkpiperiodEnd(LocalDate empkpiperiodEnd) {
		this.empkpiperiodEnd = empkpiperiodEnd;
	}



	public Double getEmpkpiprogressPercentage() {
		return empkpiprogressPercentage;
	}



	public void setEmpkpiprogressPercentage(Double empkpiprogressPercentage) {
		this.empkpiprogressPercentage = empkpiprogressPercentage;
	}



	public LocalDateTime getEmpkpilastUpdated() {
		return empkpilastUpdated;
	}



	public void setEmpkpilastUpdated(LocalDateTime empkpilastUpdated) {
		this.empkpilastUpdated = empkpilastUpdated;
	}



	public Status getEmpkpistatus() {
		return empkpistatus;
	}



	public void setEmpkpistatus(Status empkpistatus) {
		this.empkpistatus = empkpistatus;
	}
	
	
    
    
}