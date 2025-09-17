package com.kpi360.repository;

import com.kpi360.model.Role;
import com.kpi360.model.Company;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@EnableJpaRepositories
public interface RoleRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByRoleId(Long roleId);

    List<Role> findByRolecompany(Company rolecompany);
    List<Role> findByRolecompany_CompanyId(Long companyId);

    Optional<Role> findByRoleNameAndRolecompany(String roleName, Company rolecompany);
    List<Role> findByRoleNameContainingIgnoreCase(String keyword);

    List<Role> findByRoledescription(String roledescription);
    List<Role> findByRoledescriptionContainingIgnoreCase(String keyword);

    List<Role> findByRoleisAdminTrue();
    List<Role> findByRoleisAdminFalse();

    List<Role> findByRolecreatedOn(LocalDateTime rolecreatedOn);
    List<Role> findByRolecreatedOnBetween(LocalDateTime start, LocalDateTime end);

    List<Role> findByRoleupdatedOn(LocalDateTime roleupdatedOn);
    List<Role> findByRoleupdatedOnBetween(LocalDateTime start, LocalDateTime end);

    boolean existsByRoleNameAndRolecompany(String roleName, Company rolecompany);
}
