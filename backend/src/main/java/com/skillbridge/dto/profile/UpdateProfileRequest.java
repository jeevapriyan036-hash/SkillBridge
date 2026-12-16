package com.skillbridge.dto.profile;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
        @NotBlank(message = "Name is required")
        @Size(min = 2, max = 120, message = "Name must be between 2 and 120 characters")
        String name,

        @Size(max = 160)
        String college,

        @Size(max = 120)
        String degree,

        @Size(max = 40)
        String yearOfStudy,

        @Size(max = 500)
        String technicalInterests,

        Long targetCareerRoleId
) {}
