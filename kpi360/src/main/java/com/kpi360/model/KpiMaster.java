package com.kpi360.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "kpi_master")
public class KpiMaster {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "kpi_360_kpi_id")
    private Long kpiId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "kpi_360_comp_id", nullable = false)
    private Company kpicompany;

    @Column(name = "kpi_360_kpi_name", nullable = false, length = 200)
    private String kpiName;

    @Column(name = "kpi_360_category", length = 100)
    private String kpicategory;

    @Column(name = "kpi_360_description", length = 500)
    private String kpidescription;

    @Column(name = "kpi_360_formula", length = 500)
    private String kpiformula;

    @Column(name = "kpi_360_weightage")
    private Double kpiweightage;

    @Column(name = "kpi_360_is_active", nullable = false)
    private boolean kpiisActive = true;

    @Column(name = "kpi_360_created_on", nullable = false, updatable = false)
    private LocalDateTime kpicreatedOn = LocalDateTime.now();

    @Column(name = "kpi_360_updated_on")
    private LocalDateTime kpiupdatedOn = LocalDateTime.now();

	

	public KpiMaster(Long kpiId, Company kpicompany, String kpiName, String kpicategory, String kpidescription,
			String kpiformula, Double kpiweightage, boolean kpiisActive, LocalDateTime kpicreatedOn,
			LocalDateTime kpiupdatedOn) {
		super();
		this.kpiId = kpiId;
		this.kpicompany = kpicompany;
		this.kpiName = kpiName;
		this.kpicategory = kpicategory;
		this.kpidescription = kpidescription;
		this.kpiformula = kpiformula;
		this.kpiweightage = kpiweightage;
		this.kpiisActive = kpiisActive;
		this.kpicreatedOn = kpicreatedOn;
		this.kpiupdatedOn = kpiupdatedOn;
	}



	@Override
	public String toString() {
		return "KpiMaster [kpiId=" + kpiId + ", kpicompany=" + kpicompany + ", kpiName=" + kpiName + ", kpicategory="
				+ kpicategory + ", kpidescription=" + kpidescription + ", kpiformula=" + kpiformula + ", kpiweightage="
				+ kpiweightage + ", kpiisActive=" + kpiisActive + ", kpicreatedOn=" + kpicreatedOn + ", kpiupdatedOn="
				+ kpiupdatedOn + "]";
	}



	public Long getKpiId() {
		return kpiId;
	}



	public void setKpiId(Long kpiId) {
		this.kpiId = kpiId;
	}



	public Company getKpicompany() {
		return kpicompany;
	}



	public void setKpicompany(Company kpicompany) {
		this.kpicompany = kpicompany;
	}



	public String getKpiName() {
		return kpiName;
	}



	public void setKpiName(String kpiName) {
		this.kpiName = kpiName;
	}



	public String getKpicategory() {
		return kpicategory;
	}



	public void setKpicategory(String kpicategory) {
		this.kpicategory = kpicategory;
	}



	public String getKpidescription() {
		return kpidescription;
	}



	public void setKpidescription(String kpidescription) {
		this.kpidescription = kpidescription;
	}



	public String getKpiformula() {
		return kpiformula;
	}



	public void setKpiformula(String kpiformula) {
		this.kpiformula = kpiformula;
	}



	public Double getKpiweightage() {
		return kpiweightage;
	}



	public void setKpiweightage(Double kpiweightage) {
		this.kpiweightage = kpiweightage;
	}



	public boolean isKpiisActive() {
		return kpiisActive;
	}



	public void setKpiisActive(boolean kpiisActive) {
		this.kpiisActive = kpiisActive;
	}



	public LocalDateTime getKpicreatedOn() {
		return kpicreatedOn;
	}



	public void setKpicreatedOn(LocalDateTime kpicreatedOn) {
		this.kpicreatedOn = kpicreatedOn;
	}



	public LocalDateTime getKpiupdatedOn() {
		return kpiupdatedOn;
	}



	public void setKpiupdatedOn(LocalDateTime kpiupdatedOn) {
		this.kpiupdatedOn = kpiupdatedOn;
	}



	public KpiMaster() {
		super();
		// TODO Auto-generated constructor stub
	}
    
    
    
}