package com.kpi360.model;

import jakarta.persistence.*;

@Entity
@Table(name = "role_permission")
public class RolePermission {

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "kpi_360_role_id", nullable = false)
    private Role kpi_360_role;

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "kpi_360_permission_id", nullable = false)
    private Permission kpi_360_permission;

	public Role getKpi_360_role() {
		return kpi_360_role;
	}

	public void setKpi_360_role(Role kpi_360_role) {
		this.kpi_360_role = kpi_360_role;
	}

	public Permission getKpi_360_permission() {
		return kpi_360_permission;
	}

	public void setKpi_360_permission(Permission kpi_360_permission) {
		this.kpi_360_permission = kpi_360_permission;
	}

	@Override
	public String toString() {
		return "RolePermission [kpi_360_role=" + kpi_360_role + ", kpi_360_permission=" + kpi_360_permission + "]";
	}

	public RolePermission(Role kpi_360_role, Permission kpi_360_permission) {
		super();
		this.kpi_360_role = kpi_360_role;
		this.kpi_360_permission = kpi_360_permission;
	}

	public RolePermission() {
		super();
		// TODO Auto-generated constructor stub
	}
}