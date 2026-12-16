package com.skillbridge.dto.profile;

public record ProfileResponse(
        Long userId,
        String email,
        String name,
        String college,
        String degree,
        String yearOfStudy,
        String technicalInterests,
        Long targetCareerRoleId,
        String targetCareerRoleName,
        String targetCareerRoleSlug
) {}
