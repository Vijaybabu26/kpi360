package com.kpi360.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;

@Entity
@Table(name = "employee", indexes = @Index(name = "idx_kpi_360_employee_email", columnList = "kpi_360_email"))
public class Employee {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "kpi_360_emp_id")
    private Long empId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "kpi_360_comp_id", nullable = false)
    private Company empcompany;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "kpi_360_dept_id")
    private Department empdepartment;

    @Column(name = "kpi_360_emp_name", nullable = false, length = 150)
    private String empName;

    @Column(name = "kpi_360_designation", length = 100)
    private String empdesignation;

    @Column(name = "kpi_360_email", nullable = false, unique = true, length = 150)
    private String empemail;

    @Column(name = "kpi_360_phone", length = 20)
    private String empphone;

    @Column(name = "kpi_360_date_joined")
    private LocalDate empdateJoined = LocalDate.now();

    @Column(name = "kpi_360_profile_photo")
    private String empprofilePhoto;

    @Column(name = "kpi_360_password_hash", nullable = false, length = 255)
    private String emppasswordHash;

    @Column(name = "kpi_360_last_login")
    private LocalDateTime emplastLogin;

    @Column(name = "kpi_360_is_online")
    private boolean empisOnline = false;

    @Column(name = "kpi_360_is_active", nullable = false)
    private boolean empisActive = true;

    @Column(name = "kpi_360_created_on", nullable = false, updatable = false)
    private LocalDateTime empcreatedOn = LocalDateTime.now();

    @Column(name = "kpi_360_updated_on")
    private LocalDateTime empupdatedOn = LocalDateTime.now();

    @Enumerated(EnumType.STRING)
    @Column(name = "kpi_360_employee_type")
    private EmployeeType empType = EmployeeType.FULL_TIME;

    @Column(name = "kpi_360_locale", length = 10)
    private String emplocale = "en_US";

    public enum EmployeeType {
        FULL_TIME, PART_TIME, CONTRACTOR
    }

	public Long getEmpId() {
		return empId;
	}

	public void setEmpId(Long empId) {
		this.empId = empId;
	}

	public Company getEmpcompany() {
		return empcompany;
	}

	public void setEmpcompany(Company empcompany) {
		this.empcompany = empcompany;
	}

	public Department getEmpdepartment() {
		return empdepartment;
	}

	public void setEmpdepartment(Department empdepartment) {
		this.empdepartment = empdepartment;
	}

	public String getEmpName() {
		return empName;
	}

	public void setEmpName(String empName) {
		this.empName = empName;
	}

	public String getEmpdesignation() {
		return empdesignation;
	}

	public void setEmpdesignation(String empdesignation) {
		this.empdesignation = empdesignation;
	}

	public String getEmpemail() {
		return empemail;
	}

	public void setEmpemail(String empemail) {
		this.empemail = empemail;
	}

	public String getEmpphone() {
		return empphone;
	}

	public void setEmpphone(String empphone) {
		this.empphone = empphone;
	}

	public LocalDate getEmpdateJoined() {
		return empdateJoined;
	}

	public void setEmpdateJoined(LocalDate empdateJoined) {
		this.empdateJoined = empdateJoined;
	}

//	public byte[] getEmpprofilePhoto() {
//		return empprofilePhoto;
//	}
//
//	public void setEmpprofilePhoto(byte[] empprofilePhoto) {
//		this.empprofilePhoto = empprofilePhoto;
//	}
	

	public String getEmppasswordHash() {
		return emppasswordHash;
	}

	public String getEmpprofilePhoto() {
		return empprofilePhoto;
	}

	public void setEmpprofilePhoto(String empprofilePhoto) {
		this.empprofilePhoto = empprofilePhoto;
	}

	public void setEmppasswordHash(String emppasswordHash) {
		this.emppasswordHash = emppasswordHash;
	}

	public LocalDateTime getEmplastLogin() {
		return emplastLogin;
	}

	public void setEmplastLogin(LocalDateTime emplastLogin) {
		this.emplastLogin = emplastLogin;
	}

	public boolean isEmpisOnline() {
		return empisOnline;
	}

	public void setEmpisOnline(boolean empisOnline) {
		this.empisOnline = empisOnline;
	}

	public boolean isEmpisActive() {
		return empisActive;
	}

	public void setEmpisActive(boolean empisActive) {
		this.empisActive = empisActive;
	}

	public LocalDateTime getEmpcreatedOn() {
		return empcreatedOn;
	}

	public void setEmpcreatedOn(LocalDateTime empcreatedOn) {
		this.empcreatedOn = empcreatedOn;
	}

	public LocalDateTime getEmpupdatedOn() {
		return empupdatedOn;
	}

	public void setEmpupdatedOn(LocalDateTime empupdatedOn) {
		this.empupdatedOn = empupdatedOn;
	}

	public EmployeeType getEmpType() {
		return empType;
	}

	public void setEmpType(EmployeeType empType) {
		this.empType = empType;
	}

	public String getEmplocale() {
		return emplocale;
	}

	public void setEmplocale(String emplocale) {
		this.emplocale = emplocale;
	}

	@Override
	public String toString() {
		return "Employee [empId=" + empId + ", empcompany=" + empcompany + ", empdepartment=" + empdepartment
				+ ", empName=" + empName + ", empdesignation=" + empdesignation + ", empemail=" + empemail
				+ ", empphone=" + empphone + ", empdateJoined=" + empdateJoined + ", empprofilePhoto="
				+ empprofilePhoto + ", emppasswordHash=" + emppasswordHash + ", emplastLogin="
				+ emplastLogin + ", empisOnline=" + empisOnline + ", empisActive=" + empisActive + ", empcreatedOn="
				+ empcreatedOn + ", empupdatedOn=" + empupdatedOn + ", empType=" + empType + ", emplocale=" + emplocale
				+ "]";
	}

	public Employee(Long empId, Company empcompany, Department empdepartment, String empName, String empdesignation,
			String empemail, String empphone, LocalDate empdateJoined, String empprofilePhoto, String emppasswordHash,
			LocalDateTime emplastLogin, boolean empisOnline, boolean empisActive, LocalDateTime empcreatedOn,
			LocalDateTime empupdatedOn, EmployeeType empType, String emplocale) {
		super();
		this.empId = empId;
		this.empcompany = empcompany;
		this.empdepartment = empdepartment;
		this.empName = empName;
		this.empdesignation = empdesignation;
		this.empemail = empemail;
		this.empphone = empphone;
		this.empdateJoined = empdateJoined;
		this.empprofilePhoto = empprofilePhoto;
		this.emppasswordHash = emppasswordHash;
		this.emplastLogin = emplastLogin;
		this.empisOnline = empisOnline;
		this.empisActive = empisActive;
		this.empcreatedOn = empcreatedOn;
		this.empupdatedOn = empupdatedOn;
		this.empType = empType;
		this.emplocale = emplocale;
	}

	public Employee() {
		super();
		// TODO Auto-generated constructor stub
	}
    
    
    
}