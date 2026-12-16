package com.skillbridge.dto.analysis;

import com.skillbridge.entity.SkillLevel;

public record SkillGapItemDto(
        Long skillId,
        String skillName,
        String skillCategory,
        SkillLevel currentLevel,
        int currentValue,
        SkillLevel requiredLevel,
        int requiredValue,
        int gap,
        double skillScorePercent,
        String status,     // READY, PARTIAL, MISSING
        String priority,   // HIGH, MEDIUM, COMPLETED
        String rationale
) {}
