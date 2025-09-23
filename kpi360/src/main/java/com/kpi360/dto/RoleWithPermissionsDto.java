package com.kpi360.dto;

import java.util.List;

public class RoleWithPermissionsDto {
    private Long roleId;
    private String roleName;
    private List<PermissionDto> permissions;

    // Getters and Setters
    public Long getRoleId() {
        return roleId;
    }
    public void setRoleId(Long roleId) {
        this.roleId = roleId;
    }
    public String getRoleName() {
        return roleName;
    }
    public void setRoleName(String roleName) {
        this.roleName = roleName;
    }
    public List<PermissionDto> getPermissions() {
        return permissions;
    }
    public void setPermissions(List<PermissionDto> permissions) {
        this.permissions = permissions;
    }
}