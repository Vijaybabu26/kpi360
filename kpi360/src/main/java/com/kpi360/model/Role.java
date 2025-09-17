package com.kpi360.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "role", uniqueConstraints = @UniqueConstraint(columnNames = {"kpi_360_comp_id", "kpi_360_role_name"}))
public class Role {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "kpi_360_role_id")
    private Long roleId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "kpi_360_comp_id", nullable = false)
    private Company rolecompany;

    @Column(name = "kpi_360_role_name", nullable = false, length = 100)
    private String roleName;

    @Column(name = "kpi_360_description", length = 255)
    private String roledescription;

    @Column(name = "kpi_360_is_admin", nullable = false)
    private boolean roleisAdmin = false;

    @Column(name = "kpi_360_created_on", nullable = false, updatable = false)
    private LocalDateTime rolecreatedOn = LocalDateTime.now();

    @Column(name = "kpi_360_updated_on")
    private LocalDateTime roleupdatedOn = LocalDateTime.now();

	public Long getRoleId() {
		return roleId;
	}

	public void setRoleId(Long roleId) {
		this.roleId = roleId;
	}

	public Company getRolecompany() {
		return rolecompany;
	}

	public void setRolecompany(Company rolecompany) {
		this.rolecompany = rolecompany;
	}

	public String getRoleName() {
		return roleName;
	}

	public void setRoleName(String roleName) {
		this.roleName = roleName;
	}

	public String getRoledescription() {
		return roledescription;
	}

	public void setRoledescription(String roledescription) {
		this.roledescription = roledescription;
	}

	public boolean isRoleisAdmin() {
		return roleisAdmin;
	}

	public void setRoleisAdmin(boolean roleisAdmin) {
		this.roleisAdmin = roleisAdmin;
	}

	public LocalDateTime getRolecreatedOn() {
		return rolecreatedOn;
	}

	public void setRolecreatedOn(LocalDateTime rolecreatedOn) {
		this.rolecreatedOn = rolecreatedOn;
	}

	public LocalDateTime getRoleupdatedOn() {
		return roleupdatedOn;
	}

	public void setRoleupdatedOn(LocalDateTime roleupdatedOn) {
		this.roleupdatedOn = roleupdatedOn;
	}

	@Override
	public String toString() {
		return "Role [roleId=" + roleId + ", rolecompany=" + rolecompany + ", roleName=" + roleName
				+ ", roledescription=" + roledescription + ", roleisAdmin=" + roleisAdmin + ", rolecreatedOn="
				+ rolecreatedOn + ", roleupdatedOn=" + roleupdatedOn + "]";
	}

	public Role(Long roleId, Company rolecompany, String roleName, String roledescription, boolean roleisAdmin,
			LocalDateTime rolecreatedOn, LocalDateTime roleupdatedOn) {
		super();
		this.roleId = roleId;
		this.rolecompany = rolecompany;
		this.roleName = roleName;
		this.roledescription = roledescription;
		this.roleisAdmin = roleisAdmin;
		this.rolecreatedOn = rolecreatedOn;
		this.roleupdatedOn = roleupdatedOn;
	}

	public Role() {
		super();
		// TODO Auto-generated constructor stub
	}
    
    
    
    
}