package com.skillbridge.repository;

import com.skillbridge.entity.RoleSkillRequirement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RoleSkillRequirementRepository extends JpaRepository<RoleSkillRequirement, Long> {
    List<RoleSkillRequirement> findByCareerRoleIdOrderByImportanceOrderAsc(Long careerRoleId);
}
