package com.kpi360.repository;

import com.kpi360.model.Skill;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SkillRepository extends JpaRepository<Skill, Long> {
    boolean existsBySkillName(String skillName);

    @Query("SELECT s FROM Skill s WHERE " +
           "(:name IS NULL OR LOWER(s.skillName) LIKE LOWER(CONCAT('%', :name, '%'))) AND " +
           "(:category IS NULL OR LOWER(s.category) LIKE LOWER(CONCAT('%', :category, '%'))) AND " +
           "s.skillisActive = true")
    Page<Skill> findActiveSkillsByFilters(
        @Param("name") String name,
        @Param("category") String category,
        Pageable pageable
    );

    List<Skill> findBySkillisActiveTrue();
}