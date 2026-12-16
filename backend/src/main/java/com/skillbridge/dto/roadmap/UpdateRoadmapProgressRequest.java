package com.skillbridge.dto.roadmap;

import com.skillbridge.entity.RoadmapStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateRoadmapProgressRequest(
        @NotNull(message = "Roadmap status is required")
        RoadmapStatus status,

        @Size(max = 400, message = "Notes cannot exceed 400 characters")
        String notes
) {}
