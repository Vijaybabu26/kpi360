package com.kpi360.controller;

import com.kpi360.dto.AssignPermissionsRequest;
import com.kpi360.dto.RoleWithPermissionsDto;
import com.kpi360.service.RolePermissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/role-permissions")
public class RolePermissionController {

    @Autowired
    private RolePermissionService rolePermissionService;

    @GetMapping("/{roleId}")
    public ResponseEntity<RoleWithPermissionsDto> getRolePermissions(@PathVariable Long roleId) {
        RoleWithPermissionsDto roleWithPermissions = rolePermissionService.getRoleWithPermissions(roleId);
        return ResponseEntity.ok(roleWithPermissions);
    }

    @PutMapping("/{roleId}")
    public ResponseEntity<Void> assignPermissions(@PathVariable Long roleId, @RequestBody AssignPermissionsRequest request) {
        rolePermissionService.assignPermissionsToRole(roleId, request.getPermissionIds());
        return ResponseEntity.noContent().build();
    }
}