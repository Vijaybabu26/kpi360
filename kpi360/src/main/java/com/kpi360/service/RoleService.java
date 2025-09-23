package com.kpi360.service;

import com.kpi360.dto.RoleDto;
import com.kpi360.model.Role;
import com.kpi360.model.Company;
import com.kpi360.repository.RoleRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class RoleService {

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private CompanyService companyService; // Assuming a CompanyService exists to get the Company entity

    public RoleDto createRole(RoleDto roleDto) {
        Company company = companyService.getCompanyById(roleDto.getCompanyId());
        Role role = new Role();
        role.setRolecompany(company);
        role.setRoleName(roleDto.getRoleName());
        role.setRoledescription(roleDto.getRoleDescription());
        role.setRoleisAdmin(roleDto.isAdmin());

        Role savedRole = roleRepository.save(role);
        return convertToDto(savedRole);
    }

    public List<RoleDto> getAllRoles() {
        return roleRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public Optional<RoleDto> getRoleById(Long id) {
        return roleRepository.findById(id).map(this::convertToDto);
    }

    @Transactional
    public RoleDto updateRole(Long id, RoleDto roleDto) {
        Role existingRole = roleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Role not found with id " + id));

        existingRole.setRoleName(roleDto.getRoleName());
        existingRole.setRoledescription(roleDto.getRoleDescription());
        existingRole.setRoleisAdmin(roleDto.isAdmin());
        existingRole.setRoleisAdmin(roleDto.isActive());

        Role updatedRole = roleRepository.save(existingRole);
        return convertToDto(updatedRole);
    }

    public void deleteRole(Long id) {
        // Soft delete logic can be implemented here by setting a flag
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Role not found with id " + id));
//        role.setRoleisAdmin(true); // Using isAdmin as a proxy for active, as per your model
        roleRepository.delete(role);
    }

    private RoleDto convertToDto(Role role) {
        RoleDto dto = new RoleDto();
        dto.setRoleId(role.getRoleId());
        dto.setCompanyId(role.getRolecompany().getCompanyId());
        dto.setRoleName(role.getRoleName());
        dto.setRoleDescription(role.getRoledescription());
        dto.setAdmin(role.isRoleisAdmin());
        return dto;
    }
}