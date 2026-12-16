package com.skillbridge.dto.analysis;

public record RoleReadinessSummaryDto(
        Long roleId,
        String roleName,
        String roleSlug,
        String demandTag,
        double readinessPercent,
        int skillsMetCount,
        int totalRequiredSkills,
        boolean isTargetRole
) {}
