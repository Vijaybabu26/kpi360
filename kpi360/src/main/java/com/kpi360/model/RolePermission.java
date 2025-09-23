
package com.kpi360.model;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;

@Entity
@Table(name = "role_permission")
public class RolePermission implements Serializable {

    @EmbeddedId
    private RolePermissionId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("roleId")
    @JoinColumn(name = "kpi_360_role_id", nullable = false)
    private Role role;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("permissionId")
    @JoinColumn(name = "kpi_360_permission_id", nullable = false)
    private Permission permission;

    @Column(name = "kpi_360_created_on", nullable = false, updatable = false)
    private LocalDateTime createdOn = LocalDateTime.now();

    public RolePermission() {}

    public RolePermission(RolePermissionId id) {
        this.id = id;
    }

    // Getters and Setters

    public RolePermissionId getId() {
        return id;
    }

    public void setId(RolePermissionId id) {
        this.id = id;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public Permission getPermission() {
        return permission;
    }

    public void setPermission(Permission permission) {
        this.permission = permission;
    }

    public LocalDateTime getCreatedOn() {
        return createdOn;
    }

    public void setCreatedOn(LocalDateTime createdOn) {
        this.createdOn = createdOn;
    }

    @Override
    public String toString() {
        return "RolePermission{" +
               "id=" + id +
               ", roleId=" + (role != null ? role.getRoleId() : null) +
               ", permissionId=" + (permission != null ? permission.getRoleperpermissionId() : null) +
               '}';
    }
}
//package com.kpi360.model;
//
//import jakarta.persistence.*;
//
//@Entity
//@Table(name = "role_permission")
//public class RolePermission {
//
//    @Id
//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "kpi_360_role_id", nullable = false)
//    private Role kpi_360_role;
//
//    @Id
//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "kpi_360_permission_id", nullable = false)
//    private Permission kpi_360_permission;
//
//	public Role getKpi_360_role() {
//		return kpi_360_role;
//	}
//
//	public void setKpi_360_role(Role kpi_360_role) {
//		this.kpi_360_role = kpi_360_role;
//	}
//
//	public Permission getKpi_360_permission() {
//		return kpi_360_permission;
//	}
//
//	public void setKpi_360_permission(Permission kpi_360_permission) {
//		this.kpi_360_permission = kpi_360_permission;
//	}
//
//	@Override
//	public String toString() {
//		return "RolePermission [kpi_360_role=" + kpi_360_role + ", kpi_360_permission=" + kpi_360_permission + "]";
//	}
//
//	public RolePermission(Role kpi_360_role, Permission kpi_360_permission) {
//		super();
//		this.kpi_360_role = kpi_360_role;
//		this.kpi_360_permission = kpi_360_permission;
//	}
//
//	public RolePermission() {
//		super();
//		// TODO Auto-generated constructor stub
//	}
//}