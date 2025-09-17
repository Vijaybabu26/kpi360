package com.kpi360.model;

import jakarta.persistence.*;

@Entity
@Table(name = "permission")
public class Permission {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "kpi_360_permission_id")
    private Long roleperpermissionId;

    @Column(name = "kpi_360_permission_name", nullable = false, unique = true, length = 100)
    private String rolepermissionName;

    @Column(name = "kpi_360_description", length = 255)
    private String roleperdescription;

    @Column(name = "kpi_360_category", length = 50)
    private String rolepercategory;

    

	public Permission(Long roleperpermissionId, String rolepermissionName, String roleperdescription,
			String rolepercategory) {
		super();
		this.roleperpermissionId = roleperpermissionId;
		this.rolepermissionName = rolepermissionName;
		this.roleperdescription = roleperdescription;
		this.rolepercategory = rolepercategory;
	}



	@Override
	public String toString() {
		return "Permission [roleperpermissionId=" + roleperpermissionId + ", rolepermissionName=" + rolepermissionName
				+ ", roleperdescription=" + roleperdescription + ", rolepercategory=" + rolepercategory + "]";
	}



	public Long getRoleperpermissionId() {
		return roleperpermissionId;
	}



	public void setRoleperpermissionId(Long roleperpermissionId) {
		this.roleperpermissionId = roleperpermissionId;
	}



	public String getRolepermissionName() {
		return rolepermissionName;
	}



	public void setRolepermissionName(String rolepermissionName) {
		this.rolepermissionName = rolepermissionName;
	}



	public String getRoleperdescription() {
		return roleperdescription;
	}



	public void setRoleperdescription(String roleperdescription) {
		this.roleperdescription = roleperdescription;
	}



	public String getRolepercategory() {
		return rolepercategory;
	}



	public void setRolepercategory(String rolepercategory) {
		this.rolepercategory = rolepercategory;
	}



	public Permission() {
		super();
		// TODO Auto-generated constructor stub
	}
    
    	
    
}