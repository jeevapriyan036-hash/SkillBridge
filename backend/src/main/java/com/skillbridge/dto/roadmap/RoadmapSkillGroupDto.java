package com.skillbridge.dto.roadmap;

import com.skillbridge.entity.SkillLevel;

import java.util.List;

public record RoadmapSkillGroupDto(
        Long skillId,
        String skillName,
        String skillCategory,
        SkillLevel currentLevel,
        SkillLevel requiredLevel,
        int gap,
        String priority,
        int phaseNumber,
        String phaseTitle,
        int totalHours,
        int completedStepsCount,
        int totalStepsCount,
        List<RoadmapStepDto> steps
) {}
