package com.skillbridge.controller;

import com.skillbridge.dto.roadmap.RoadmapResponse;
import com.skillbridge.dto.roadmap.RoadmapStepDto;
import com.skillbridge.dto.roadmap.UpdateRoadmapProgressRequest;
import com.skillbridge.security.AuthUser;
import com.skillbridge.service.RoadmapService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/roadmap")
public class RoadmapController {

    private final RoadmapService roadmapService;

    public RoadmapController(RoadmapService roadmapService) {
        this.roadmapService = roadmapService;
    }

    @GetMapping
    public ResponseEntity<RoadmapResponse> getRoadmap(
            @AuthenticationPrincipal AuthUser user,
            @RequestParam(required = false) Long roleId) {
        return ResponseEntity.ok(roadmapService.getPersonalizedRoadmap(user.getId(), roleId));
    }

    @PatchMapping("/steps/{stepId}/status")
    public ResponseEntity<RoadmapStepDto> updateStepProgress(
            @AuthenticationPrincipal AuthUser user,
            @PathVariable Long stepId,
            @Valid @RequestBody UpdateRoadmapProgressRequest request) {
        return ResponseEntity.ok(roadmapService.updateStepProgress(user.getId(), stepId, request));
    }
}
