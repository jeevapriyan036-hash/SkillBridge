package com.skillbridge.dto.roadmap;

import java.util.List;

public record RoadmapResponse(
        Long roleId,
        String roleName,
        double readinessPercent,
        double roadmapCompletionPercent,
        int totalEstimatedHours,
        int remainingEstimatedHours,
        int totalStepsCount,
        int completedStepsCount,
        int inProgressStepsCount,
        List<RoadmapSkillGroupDto> skillGroups
) {}
