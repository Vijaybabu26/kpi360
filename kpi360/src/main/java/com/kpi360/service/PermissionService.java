package com.kpi360.service;

import com.kpi360.dto.PermissionDto;
import com.kpi360.model.Permission;
import com.kpi360.repository.PermissionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class PermissionService {

    @Autowired
    private PermissionRepository permissionRepository;

    public PermissionDto createPermission(PermissionDto permissionDto) {
        Permission permission = new Permission();
        permission.setRolepermissionName(permissionDto.getPermissionName());
        permission.setRoleperdescription(permissionDto.getPermissionDescription());
        permission.setRolepercategory(permissionDto.getCategory());
        Permission savedPermission = permissionRepository.save(permission);
        return convertToDto(savedPermission);
    }

    public List<PermissionDto> getAllPermissions() {
        return permissionRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public Optional<PermissionDto> getPermissionById(Long id) {
        return permissionRepository.findById(id).map(this::convertToDto);
    }

    public PermissionDto updatePermission(Long id, PermissionDto permissionDto) {
        Permission existingPermission = permissionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Permission not found with id " + id));

        existingPermission.setRolepermissionName(permissionDto.getPermissionName());
        existingPermission.setRoleperdescription(permissionDto.getPermissionDescription());
        existingPermission.setRolepercategory(permissionDto.getCategory());

        Permission updatedPermission = permissionRepository.save(existingPermission);
        return convertToDto(updatedPermission);
    }

    public void deletePermission(Long id) {
        permissionRepository.deleteById(id);
    }

    private PermissionDto convertToDto(Permission permission) {
        PermissionDto dto = new PermissionDto();
        dto.setPermissionId(permission.getRoleperpermissionId());
        dto.setPermissionName(permission.getRolepermissionName());
        dto.setPermissionDescription(permission.getRoleperdescription());
        dto.setCategory(permission.getRolepercategory());
        return dto;
    }
}