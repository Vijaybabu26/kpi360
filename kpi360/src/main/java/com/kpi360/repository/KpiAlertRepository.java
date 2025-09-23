package com.kpi360.repository;

import com.kpi360.model.KpiAlert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface KpiAlertRepository extends JpaRepository<KpiAlert, Long> {

    @Query("SELECT ka FROM KpiAlert ka WHERE ka.kpiMaster.kpiId = :kpiId")
    Optional<KpiAlert> findBykpiId(@Param("kpiId") Long kpiId);

	List<KpiAlert> findByKpiMaster_KpiId(Long kpiId);
}
