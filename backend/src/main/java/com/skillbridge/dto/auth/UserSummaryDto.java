package com.skillbridge.dto.auth;

public record UserSummaryDto(
        Long id,
        String email,
        String name,
        Long targetCareerRoleId,
        String targetCareerRoleName
) {}
