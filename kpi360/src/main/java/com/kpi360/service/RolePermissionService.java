package com.kpi360.service;

import com.kpi360.dto.RoleWithPermissionsDto;
import com.kpi360.dto.PermissionDto;
import com.kpi360.model.Permission;
import com.kpi360.model.Role;
import com.kpi360.model.RolePermission;
import com.kpi360.model.RolePermissionId;
import com.kpi360.repository.PermissionRepository;
import com.kpi360.repository.RolePermissionRepository;
import com.kpi360.repository.RoleRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RolePermissionService {

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PermissionRepository permissionRepository;

    @Autowired
    private RolePermissionRepository rolePermissionRepository;

    public RoleWithPermissionsDto getRoleWithPermissions(Long roleId) {
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new RuntimeException("Role not found with id " + roleId));

        List<PermissionDto> permissions = rolePermissionRepository.findByIdRoleId(roleId).stream()
                .map(RolePermission::getPermission)
                .map(this::convertToPermissionDto)
                .collect(Collectors.toList());

        RoleWithPermissionsDto dto = new RoleWithPermissionsDto();
        dto.setRoleId(role.getRoleId());
        dto.setRoleName(role.getRoleName());
        dto.setPermissions(permissions);
        return dto;
    }

    @Transactional
    public void assignPermissionsToRole(Long roleId, List<Long> permissionIds) {
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new RuntimeException("Role not found with id " + roleId));

        // First, remove all existing permissions for the role
        rolePermissionRepository.deleteByRoleId(roleId);

        // Then, add the new permissions
        for (Long permissionId : permissionIds) {
            Permission permission = permissionRepository.findById(permissionId)
                    .orElseThrow(() -> new RuntimeException("Permission not found with id " + permissionId));
            RolePermission rolePermission = new RolePermission();
            rolePermission.setId(new RolePermissionId(roleId, permissionId));
            rolePermission.setRole(role);
            rolePermission.setPermission(permission);
            rolePermissionRepository.save(rolePermission);
        }
    }

    private PermissionDto convertToPermissionDto(Permission permission) {
        PermissionDto dto = new PermissionDto();
        dto.setPermissionId(permission.getRoleperpermissionId());
        dto.setPermissionName(permission.getRolepermissionName());
        dto.setPermissionDescription(permission.getRoleperdescription());
        dto.setCategory(permission.getRolepercategory());
        return dto;
    }
}