package com.skillbridge.dto.skill;

import com.skillbridge.entity.SkillLevel;

import java.time.Instant;

public record StudentSkillDto(
        Long id,
        Long skillId,
        String skillName,
        String skillCategory,
        String skillDescription,
        SkillLevel level,
        int levelValue,
        Instant updatedAt
) {}
