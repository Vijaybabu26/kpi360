package com.kpi360.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "skill")
public class Skill {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "kpi_360_skill_id")
    private Long skillId;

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
		return "Skill [skillId=" + skillId + ", skillName=" + skillName + ", category=" + category + ", skillisActive="
				+ skillisActive + ", skillcreatedOn=" + skillcreatedOn + "]";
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



	public Skill() {
		super();
		// TODO Auto-generated constructor stub
	}

    
}