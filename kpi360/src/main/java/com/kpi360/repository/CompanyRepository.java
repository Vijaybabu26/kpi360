package com.kpi360.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

import com.kpi360.model.Company;

@EnableJpaRepositories
public interface CompanyRepository extends JpaRepository<Company, Long> {

    Optional<Company> findByCompanyId(Long companyId);

    Optional<Company> findByCompanyName(String companyName);
    
    List<Company> findByCompanyNameContainingIgnoreCase(String keyword);

    Optional<Company> findByCompanyDomain(String companyDomain);

    List<Company> findByCompanyindustry(String companyindustry);
    List<Company> findByCompanyindustryContainingIgnoreCase(String keyword);

    List<Company> findByCompanyisActiveTrue();
    List<Company> findByCompanyisActiveFalse();

    List<Company> findByCompanycreatedOn(LocalDateTime createdOn);
    List<Company> findByCompanycreatedOnBetween(LocalDateTime start, LocalDateTime end);

//    List<Company> findByCompanyupdatedOn(LocalDateTime updatedOn);
//    List<Company> findByCompanyupdatedOnBetween(LocalDateTime start, LocalDateTime end);
    
    boolean existsByCompanyName(String companyName);
    boolean existsByCompanyDomain(String companyDomain);

    List<Company> findByCompanysubscriptionPlan(Company.SubscriptionPlan subscriptionPlan);
}
