package com.kpi360.service;

import com.kpi360.model.KpiMaster;
import com.kpi360.model.Company;
import com.kpi360.repository.KpiMasterRepository;
import com.kpi360.repository.CompanyRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class KpiMasterService {

    @Autowired
    private KpiMasterRepository kpiMasterRepository;

    // Create KPI
    public KpiMaster createKpi(KpiMaster kpiMaster) {
        return kpiMasterRepository.save(kpiMaster);
    }

    // Get KPI by ID
    public Optional<KpiMaster> getKpiById(Long id) {
        return kpiMasterRepository.findById(id);
    }

    // Update KPI
    public KpiMaster updateKpi(Long id, KpiMaster updatedKpi) {
        return kpiMasterRepository.findById(id).map(kpi -> {
            kpi.setKpiName(updatedKpi.getKpiName());
            kpi.setKpicategory(updatedKpi.getKpicategory());
            kpi.setKpidescription(updatedKpi.getKpidescription());
            kpi.setKpiformula(updatedKpi.getKpiformula());
            kpi.setKpiweightage(updatedKpi.getKpiweightage());
            kpi.setKpiisActive(updatedKpi.isKpiisActive());
            kpi.setKpiupdatedOn(updatedKpi.getKpiupdatedOn());
            kpi.setKpicompany(updatedKpi.getKpicompany());
            return kpiMasterRepository.save(kpi);
        }).orElseThrow(() -> new RuntimeException("KPI not found with id: " + id));
    }

    // Delete KPI
    public void deleteKpi(Long id) {
        if (!kpiMasterRepository.existsById(id)) {
            throw new RuntimeException("KPI not found with id: " + id);
        }
        kpiMasterRepository.deleteById(id);
    }

    // List KPIs with optional filters
    public List<KpiMaster> listKpis(Long companyId, String category, String searchKeyword) {
        Specification<KpiMaster> spec = Specification.where(null);

        if (companyId != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("kpicompany").get("companyId"), companyId));
        }

        if (category != null && !category.isBlank()) {
            spec = spec.and((root, query, cb) -> cb.equal(cb.lower(root.get("kpicategory")), category.toLowerCase()));
        }

        if (searchKeyword != null && !searchKeyword.isBlank()) {
            String likeKeyword = "%" + searchKeyword.toLowerCase() + "%";
            spec = spec.and((root, query, cb) ->
                    cb.or(
                            cb.like(cb.lower(root.get("kpiName")), likeKeyword),
                            cb.like(cb.lower(root.get("kpidescription")), likeKeyword)
                    )
            );
        }

        return kpiMasterRepository.findAll(spec);
    }

    // Convert KPI entity to safe map for JSON (avoid lazy proxy issues)
    public Map<String, Object> convertToMap(KpiMaster kpi) {
        Map<String, Object> map = new HashMap<>();
        map.put("kpiId", kpi.getKpiId());
        map.put("kpiName", kpi.getKpiName());
        map.put("kpicategory", kpi.getKpicategory());
        map.put("kpidescription", kpi.getKpidescription());
        map.put("kpiformula", kpi.getKpiformula());
        map.put("kpiweightage", kpi.getKpiweightage());
        map.put("kpiisActive", kpi.isKpiisActive());
        map.put("kpicreatedOn", kpi.getKpicreatedOn());
        map.put("kpiupdatedOn", kpi.getKpiupdatedOn());
        map.put("companyId", kpi.getKpicompany() != null ? kpi.getKpicompany().getCompanyId() : null);
        map.put("companyName", kpi.getKpicompany() != null ? kpi.getKpicompany().getCompanyName() : null);
        return map;
    }
}
