package com.kpi360.controller;

import com.kpi360.model.Skill;
import com.kpi360.service.SkillService;

import org.springframework.data.repository.query.Param;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/company/{companyId}/skills")
public class SkillController {

    private final SkillService skillService;

    public SkillController(SkillService skillService) {
        this.skillService = skillService;
    }

    // Create Skill for Company
    @PostMapping
    public ResponseEntity<Map<String, Object>> addSkill(
            @PathVariable Long companyId,
            @RequestBody Skill skill) {
        try {
            Skill savedSkill = skillService.addSkillToCompany(companyId, skill);
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                    "status", "success",
                    "message", "Skill added successfully",
                    "data", savedSkill
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                    "status", "error",
                    "message", e.getMessage()
            ));
        }
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getSkills(@PathVariable Long companyId) {
        try {
            List<Skill> skills = skillService.getSkillsByCompany(companyId);
            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "message", "Skills retrieved successfully",
                    "data", skills
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                    "status", "error",
                    "message", e.getMessage()
            ));
        }
    }

    @GetMapping("/{skillId}")
    public ResponseEntity<Map<String, Object>> getSkill(
            @PathVariable Long companyId,
            @PathVariable Long skillId) {
        try {
            Skill skill = skillService.getSkillOfCompany(companyId, skillId);
            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "message", "Skill retrieved successfully",
                    "data", skill
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                    "status", "error",
                    "message", e.getMessage()
            ));
        }
    }
    
    
    // Update Skill of Company
    @PutMapping("/{skillId}")
    public ResponseEntity<Map<String, Object>> updateSkill(
            @PathVariable Long companyId,
            @PathVariable Long skillId,
            @RequestBody Skill skillRequest) {
        try {
            Skill updatedSkill = skillService.updateSkillOfCompany(companyId, skillId, skillRequest);
            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "message", "Skill updated successfully",
                    "data", updatedSkill
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                    "status", "error",
                    "message", e.getMessage()
            ));
        }
    }

    // Delete Skill of Company
    @DeleteMapping("/{skillId}")
    public ResponseEntity<Map<String, Object>> deleteSkill(
            @PathVariable Long companyId,
            @PathVariable Long skillId) {
        try {
            skillService.deleteSkillOfCompany(companyId, skillId);
            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "message", "Skill deleted successfully"
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                    "status", "error",
                    "message", e.getMessage()
            ));
        }
    }
}