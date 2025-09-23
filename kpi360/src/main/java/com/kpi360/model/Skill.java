package com.kpi360.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
@JsonIgnoreProperties({"company"})
@Entity
@Table(name = "skill")
public class Skill {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "kpi_360_skill_id")
    private Long skillId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @Column(name = "kpi_360_skill_name", nullable = false, unique = true, length = 100)
    private String skillName;

    @Column(name = "kpi_360_category", length = 100)
    private String category;

    @Column(name = "kpi_360_is_active", nullable = false)
    private boolean skillisActive = true;

    @Column(name = "kpi_360_created_on", nullable = false, updatable = false)
    private LocalDateTime skillcreatedOn = LocalDateTime.now();
    
 
    

	@Override
	public String toString() {
		return "Skill [skillId=" + skillId + ", company=" + company + ", skillName=" + skillName + ", category="
				+ category + ", skillisActive=" + skillisActive + ", skillcreatedOn=" + skillcreatedOn + "]";
	}



	public Long getSkillId() {
		return skillId;
	}



	public void setSkillId(Long skillId) {
		this.skillId = skillId;
	}



	public String getSkillName() {
		return skillName;
	}



	public void setSkillName(String skillName) {
		this.skillName = skillName;
	}



	public String getCategory() {
		return category;
	}



	public void setCategory(String category) {
		this.category = category;
	}



	public boolean isSkillisActive() {
		return skillisActive;
	}



	public void setSkillisActive(boolean skillisActive) {
		this.skillisActive = skillisActive;
	}



	public LocalDateTime getSkillcreatedOn() {
		return skillcreatedOn;
	}



	public void setSkillcreatedOn(LocalDateTime skillcreatedOn) {
		this.skillcreatedOn = skillcreatedOn;
	}
	
	


	public Skill(Long skillId, Company company, String skillName, String category, boolean skillisActive,
			LocalDateTime skillcreatedOn) {
		super();
		this.skillId = skillId;
		this.company = company;
		this.skillName = skillName;
		this.category = category;
		this.skillisActive = skillisActive;
		this.skillcreatedOn = skillcreatedOn;
	}



	public Company getCompany() {
		return company;
	}



	public void setCompany(Company company) {
		this.company = company;
	}



	public Skill() {
		super();
		// TODO Auto-generated constructor stub
	}

    
}