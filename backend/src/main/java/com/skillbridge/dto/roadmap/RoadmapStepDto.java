package com.skillbridge.dto.roadmap;

import com.skillbridge.entity.RoadmapStatus;
import com.skillbridge.entity.SkillLevel;

import java.time.Instant;

public record RoadmapStepDto(
        Long stepId,
        Long skillId,
        String skillName,
        SkillLevel targetLevel,
        int stepOrder,
        String title,
        String resourceType,
        String provider,
        String resourceUrl,
        int estimatedHours,
        String description,
        RoadmapStatus status,
        String notes,
        Instant updatedAt
) {}
