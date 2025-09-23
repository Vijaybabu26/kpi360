package com.kpi360.repository;

import com.kpi360.model.KpiMaster;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface KpiMasterRepository extends JpaRepository<KpiMaster, Long> {

    Page<KpiMaster> findAllByKpicompany_CompanyId(Long companyId, Pageable pageable);

    @Query("SELECT k FROM KpiMaster k WHERE k.kpicompany.companyId = :companyId " +
           "AND (:name IS NULL OR LOWER(k.kpiName) LIKE LOWER(CONCAT('%', :name, '%'))) " +
           "AND (:category IS NULL OR LOWER(k.kpicategory) LIKE LOWER(CONCAT('%', :category, '%'))) " +
           "AND k.kpiisActive = true")
    Page<KpiMaster> searchKpis(@Param("companyId") Long companyId,
                               @Param("name") String name,
                               @Param("category") String category,
                               Pageable pageable);
    
    boolean existsByKpiName(String kpiName);

	List<KpiMaster> findAll(Specification<KpiMaster> spec);
}
