package com.kpi360.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "department", uniqueConstraints = @UniqueConstraint(columnNames = {"kpi_360_comp_id", "kpi_360_dept_name"}))
public class Department {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "kpi_360_dept_id")
    private Long deptId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "kpi_360_comp_id", nullable = false)
    private Company deptcompany;

    @Column(name = "kpi_360_dept_name", nullable = false, length = 100)
    private String deptName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "kpi_360_dept_head_id")
    private Employee deptHead;

    @Column(name = "kpi_360_description", length = 255)
    private String deptdescription;

    @Column(name = "kpi_360_created_on", nullable = false, updatable = false)
    private LocalDateTime deptcreatedOn = LocalDateTime.now();

    @Column(name = "kpi_360_updated_on")
    private LocalDateTime deptupdatedOn = LocalDateTime.now();

	public Long getDeptId() {
		return deptId;
	}

	public void setDeptId(Long deptId) {
		this.deptId = deptId;
	}

	public Company getDeptcompany() {
		return deptcompany;
	}

	public void setDeptcompany(Company deptcompany) {
		this.deptcompany = deptcompany;
	}

	public String getDeptName() {
		return deptName;
	}

	public void setDeptName(String deptName) {
		this.deptName = deptName;
	}

	public Employee getDeptHead() {
		return deptHead;
	}

	public void setDeptHead(Employee deptHead) {
		this.deptHead = deptHead;
	}

	public String getDeptdescription() {
		return deptdescription;
	}

	public void setDeptdescription(String deptdescription) {
		this.deptdescription = deptdescription;
	}

	public LocalDateTime getDeptcreatedOn() {
		return deptcreatedOn;
	}

	public void setDeptcreatedOn(LocalDateTime deptcreatedOn) {
		this.deptcreatedOn = deptcreatedOn;
	}

	public LocalDateTime getDeptupdatedOn() {
		return deptupdatedOn;
	}

	public void setDeptupdatedOn(LocalDateTime deptupdatedOn) {
		this.deptupdatedOn = deptupdatedOn;
	}

	@Override
	public String toString() {
		return "Department [deptId=" + deptId + ", deptcompany=" + deptcompany + ", deptName=" + deptName
				+ ", deptHead=" + deptHead + ", deptdescription=" + deptdescription + ", deptcreatedOn=" + deptcreatedOn
				+ ", deptupdatedOn=" + deptupdatedOn + "]";
	}

	public Department(Long deptId, Company deptcompany, String deptName, Employee deptHead, String deptdescription,
			LocalDateTime deptcreatedOn, LocalDateTime deptupdatedOn) {
		super();
		this.deptId = deptId;
		this.deptcompany = deptcompany;
		this.deptName = deptName;
		this.deptHead = deptHead;
		this.deptdescription = deptdescription;
		this.deptcreatedOn = deptcreatedOn;
		this.deptupdatedOn = deptupdatedOn;
	}

	public Department() {
		super();
		// TODO Auto-generated constructor stub
	}
    
    
    
}