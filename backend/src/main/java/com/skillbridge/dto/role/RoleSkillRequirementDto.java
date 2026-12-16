package com.skillbridge.dto.role;

import com.skillbridge.entity.SkillLevel;

public record RoleSkillRequirementDto(
        Long skillId,
        String skillName,
        String skillCategory,
        SkillLevel requiredLevel,
        int requiredValue,
        int importanceOrder,
        String rationale
) {}
