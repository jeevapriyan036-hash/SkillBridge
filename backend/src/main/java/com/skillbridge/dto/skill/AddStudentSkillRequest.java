package com.skillbridge.dto.skill;

import com.skillbridge.entity.SkillLevel;
import jakarta.validation.constraints.NotNull;

public record AddStudentSkillRequest(
        @NotNull(message = "Skill ID is required")
        Long skillId,

        @NotNull(message = "Skill level is required")
        SkillLevel level
) {}
