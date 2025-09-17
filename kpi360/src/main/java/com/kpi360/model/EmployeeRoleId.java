package com.kpi360.model;

import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class EmployeeRoleId implements Serializable {

    private Long empId;
    private Long roleId;

    public EmployeeRoleId() {}

    public EmployeeRoleId(Long empId, Long roleId) {
        this.empId = empId;
        this.roleId = roleId;
    }

    public Long getEmpId() {
        return empId;
    }

    public void setEmpId(Long empId) {
        this.empId = empId;
    }

    public Long getRoleId() {
        return roleId;
    }

    public void setRoleId(Long roleId) {
        this.roleId = roleId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof EmployeeRoleId)) return false;
        EmployeeRoleId that = (EmployeeRoleId) o;
        return Objects.equals(empId, that.empId) &&
               Objects.equals(roleId, that.roleId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(empId, roleId);
    }
}
