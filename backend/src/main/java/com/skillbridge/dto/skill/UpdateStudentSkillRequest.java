package com.skillbridge.dto.skill;

import com.skillbridge.entity.SkillLevel;
import jakarta.validation.constraints.NotNull;

public record UpdateStudentSkillRequest(
        @NotNull(message = "Skill level is required")
        SkillLevel level
) {}
