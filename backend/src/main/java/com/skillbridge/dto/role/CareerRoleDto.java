package com.skillbridge.dto.role;

import java.util.List;

public record CareerRoleDto(
        Long id,
        String name,
        String slug,
        String shortDescription,
        String overview,
        String demandTag,
        int requiredSkillCount,
        List<RoleSkillRequirementDto> requiredSkills
) {}
