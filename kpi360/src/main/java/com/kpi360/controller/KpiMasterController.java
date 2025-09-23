package com.kpi360.controller;

import com.kpi360.model.KpiMaster;
import com.kpi360.service.KpiMasterService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
@RestController
@RequestMapping("/kpi")
public class KpiMasterController {

    @Autowired
    private KpiMasterService kpiMasterService;

    // Create KPI
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> createKpi(@RequestBody KpiMaster kpiMaster) {
        try {
            KpiMaster createdKpi = kpiMasterService.createKpi(kpiMaster);
            Map<String, Object> response = kpiMasterService.convertToMap(createdKpi);
            response.put("status", "success");
            response.put("message", "KPI created successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of(
                        "status", "error",
                        "message", "Failed to create KPI",
                        "error", e.getMessage()
                    ));
        }
    }

    // Get all KPIs
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getAllKpis(
            @RequestParam(required = false) Long companyId,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String searchKeyword) {

        try {
            List<KpiMaster> kpis = kpiMasterService.listKpis(companyId, category, searchKeyword);
            List<Map<String, Object>> kpiList = kpis.stream()
                    .map(kpiMasterService::convertToMap)
                    .collect(Collectors.toList());

            Map<String, Object> response = new HashMap<>();
            response.put("kpis", kpiList);
            response.put("status", "success");
            response.put("message", "KPIs retrieved successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of(
                        "status", "error",
                        "message", "Failed to retrieve KPIs",
                        "error", e.getMessage()
                    ));
        }
    }

    // Get KPI by ID
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getKpiById(@PathVariable Long id) {
        try {
            KpiMaster kpi = kpiMasterService.getKpiById(id).orElse(null);
            if (kpi == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of(
                            "status", "error",
                            "message", "KPI not found"
                        ));
            }
            Map<String, Object> response = kpiMasterService.convertToMap(kpi);
            response.put("status", "success");
            response.put("message", "KPI retrieved successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of(
                        "status", "error",
                        "message", "Failed to retrieve KPI",
                        "error", e.getMessage()
                    ));
        }
    }

    // Update KPI
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> updateKpi(@PathVariable Long id, @RequestBody KpiMaster updatedKpi) {
        try {
            KpiMaster kpi = kpiMasterService.updateKpi(id, updatedKpi);
            Map<String, Object> response = kpiMasterService.convertToMap(kpi);
            response.put("status", "success");
            response.put("message", "KPI updated successfully");
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of(
                        "status", "error",
                        "message", e.getMessage()
                    ));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of(
                        "status", "error",
                        "message", "Failed to update KPI",
                        "error", e.getMessage()
                    ));
        }
    }

    // Delete KPI
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> deleteKpi(@PathVariable Long id) {
        try {
            kpiMasterService.deleteKpi(id);
            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "message", "KPI deleted successfully with id: " + id
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of(
                        "status", "error",
                        "message", e.getMessage()
                    ));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of(
                        "status", "error",
                        "message", "Failed to delete KPI",
                        "error", e.getMessage()
                    ));
        }
    }
}
