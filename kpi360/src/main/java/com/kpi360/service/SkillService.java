package com.kpi360.service;

import com.kpi360.model.Company;
import com.kpi360.model.Skill;
import com.kpi360.repository.CompanyRepository;
import com.kpi360.repository.SkillRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class SkillService {

    private final SkillRepository skillRepository;
    private final CompanyRepository companyRepository;

    @Autowired
    public SkillService(SkillRepository skillRepository, CompanyRepository companyRepository) {
        this.skillRepository = skillRepository;
        this.companyRepository = companyRepository;
    }

    // Create Skill
    public Skill addSkillToCompany(Long companyId, Skill skillRequest) {
        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new RuntimeException("Company not found with ID: " + companyId));
        skillRequest.setCompany(company);
        return skillRepository.save(skillRequest);
    }

    // Read all skills of company
    public List<Skill> getSkillsByCompany(Long companyId) {
        companyRepository.findById(companyId)
                .orElseThrow(() -> new RuntimeException("Company not found with ID: " + companyId));
        return skillRepository.findByCompanyCompanyId(companyId);
    }

    // Read single skill of company
    public Skill getSkillOfCompany(Long companyId, Long skillId) {
        return skillRepository.findBySkillIdAndCompanyCompanyId(skillId, companyId)
                .orElseThrow(() -> new RuntimeException("Skill not found with ID: " + skillId + " for company ID: " + companyId));
    }

    // Update skill of company
    public Skill updateSkillOfCompany(Long companyId, Long skillId, Skill skillRequest) {
        Skill existing = getSkillOfCompany(companyId, skillId);
        existing.setSkillName(skillRequest.getSkillName());
        existing.setCategory(skillRequest.getCategory());
        existing.setSkillisActive(skillRequest.isSkillisActive());
        return skillRepository.save(existing);
    }

    // Delete skill of company
    public void deleteSkillOfCompany(Long companyId, Long skillId) {
        Skill existing = getSkillOfCompany(companyId, skillId);
        skillRepository.delete(existing);
    }
}