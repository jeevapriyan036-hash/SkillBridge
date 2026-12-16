package com.skillbridge.dto.analysis;

import java.util.List;

public record SkillGapAnalysisResponse(
        Long roleId,
        String roleName,
        String roleSlug,
        String roleDescription,
        double overallReadinessPercent,
        int earnedPoints,
        int totalRequiredPoints,
        int totalRequiredSkills,
        int skillsMetCount,
        int skillsPartialCount,
        int skillsMissingCount,
        List<SkillGapItemDto> items
) {}
