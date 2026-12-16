package com.skillbridge.controller;

import com.skillbridge.dto.analysis.RoleReadinessSummaryDto;
import com.skillbridge.dto.analysis.SkillGapAnalysisResponse;
import com.skillbridge.security.AuthUser;
import com.skillbridge.service.SkillGapService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/gap-analysis")
public class SkillGapController {

    private final SkillGapService skillGapService;

    public SkillGapController(SkillGapService skillGapService) {
        this.skillGapService = skillGapService;
    }

    @GetMapping
    public ResponseEntity<SkillGapAnalysisResponse> analyzeGap(
            @AuthenticationPrincipal AuthUser user,
            @RequestParam(required = false) Long roleId) {
        return ResponseEntity.ok(skillGapService.analyzeGap(user.getId(), roleId));
    }

    @GetMapping("/overview")
    public ResponseEntity<List<RoleReadinessSummaryDto>> getAllRolesOverview(
            @AuthenticationPrincipal AuthUser user) {
        return ResponseEntity.ok(skillGapService.getAllRolesReadiness(user.getId()));
    }
}
