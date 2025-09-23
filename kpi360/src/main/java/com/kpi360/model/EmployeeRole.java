package com.kpi360.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "employee_role")
public class EmployeeRole {

    @EmbeddedId
    private EmployeeRoleId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("empId") // maps this entity’s empId to EmployeeRoleId.empId
    @JoinColumn(name = "kpi_360_emp_id", nullable = false)
    private Employee roleemployee;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("roleId") // maps this entity’s roleId to EmployeeRoleId.roleId
    @JoinColumn(name = "kpi_360_role_id", nullable = false)
    private Role role;

    @Column(name = "kpi_360_assigned_on", nullable = false)
    private LocalDateTime roleassignedOn = LocalDateTime.now();

    public EmployeeRole() {}

    public EmployeeRole(EmployeeRoleId id, Employee roleemployee, Role role, LocalDateTime roleassignedOn) {
        this.id = id;
        this.roleemployee = roleemployee;
        this.role = role;
        this.roleassignedOn = roleassignedOn;
    }

    public EmployeeRoleId getId() {
        return id;
    }

    public void setId(EmployeeRoleId id) {
        this.id = id;
    }

    public Employee getRoleemployee() {
        return roleemployee;
    }

    public void setRoleemployee(Employee roleemployee) {
        this.roleemployee = roleemployee;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public LocalDateTime getRoleassignedOn() {
        return roleassignedOn;
    }

    public void setRoleassignedOn(LocalDateTime roleassignedOn) {
        this.roleassignedOn = roleassignedOn;
    }

    @Override
    public String toString() {
        return "EmployeeRole{" +
                "id=" + id +
                ", roleemployee=" + (roleemployee != null ? roleemployee.getEmpId() : null) +
                ", role=" + (role != null ? role.getRoleId() : null) +
                ", roleassignedOn=" + roleassignedOn +
                '}';
    }

	
}
