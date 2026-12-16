package com.skillbridge.service;

import com.skillbridge.dto.analysis.RoleReadinessSummaryDto;
import com.skillbridge.dto.analysis.SkillGapAnalysisResponse;
import com.skillbridge.dto.analysis.SkillGapItemDto;
import com.skillbridge.entity.*;
import com.skillbridge.exception.BadRequestException;
import com.skillbridge.exception.ResourceNotFoundException;
import com.skillbridge.repository.CareerRoleRepository;
import com.skillbridge.repository.StudentProfileRepository;
import com.skillbridge.repository.StudentSkillRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class SkillGapService {

    private final CareerRoleRepository careerRoleRepository;
    private final StudentProfileRepository profileRepository;
    private final StudentSkillRepository studentSkillRepository;

    public SkillGapService(CareerRoleRepository careerRoleRepository,
                           StudentProfileRepository profileRepository,
                           StudentSkillRepository studentSkillRepository) {
        this.careerRoleRepository = careerRoleRepository;
        this.profileRepository = profileRepository;
        this.studentSkillRepository = studentSkillRepository;
    }

    @Transactional(readOnly = true)
    public SkillGapAnalysisResponse analyzeGap(Long userId, Long optionalRoleId) {
        CareerRole targetRole = resolveRole(userId, optionalRoleId);
        Map<Long, SkillLevel> studentSkills = loadStudentSkillMap(userId);
        return computeAnalysis(targetRole, studentSkills);
    }

    @Transactional(readOnly = true)
    public List<RoleReadinessSummaryDto> getAllRolesReadiness(Long userId) {
        StudentProfile profile = profileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found."));
        Long targetRoleId = profile.getTargetCareerRole() != null ? profile.getTargetCareerRole().getId() : null;
        Map<Long, SkillLevel> studentSkills = loadStudentSkillMap(userId);

        return careerRoleRepository.findAllByOrderByIdAsc()
                .stream()
                .map(role -> {
                    SkillGapAnalysisResponse analysis = computeAnalysis(role, studentSkills);
                    return new RoleReadinessSummaryDto(
                            role.getId(),
                            role.getName(),
                            role.getSlug(),
                            role.getDemandTag(),
                            analysis.overallReadinessPercent(),
                            analysis.skillsMetCount(),
                            analysis.totalRequiredSkills(),
                            targetRoleId != null && targetRoleId.equals(role.getId())
                    );
                })
                .toList();
    }

    private CareerRole resolveRole(Long userId, Long optionalRoleId) {
        if (optionalRoleId != null) {
            return careerRoleRepository.findWithSkillsById(optionalRoleId)
                    .orElseThrow(() -> new ResourceNotFoundException("Career role not found."));
        }

        StudentProfile profile = profileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found."));
        if (profile.getTargetCareerRole() == null) {
            throw new BadRequestException("Please select a target career role in your profile or choose a role to analyze.");
        }
        return careerRoleRepository.findWithSkillsById(profile.getTargetCareerRole().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Target career role not found."));
    }

    private Map<Long, SkillLevel> loadStudentSkillMap(Long userId) {
        return studentSkillRepository.findByStudentIdOrderBySkillNameAsc(userId)
                .stream()
                .collect(Collectors.toMap(ss -> ss.getSkill().getId(), StudentSkill::getLevel));
    }

    private SkillGapAnalysisResponse computeAnalysis(CareerRole role, Map<Long, SkillLevel> studentSkills) {
        List<SkillGapItemDto> items = new ArrayList<>();
        int earnedPoints = 0;
        int totalRequiredPoints = 0;
        int metCount = 0;
        int partialCount = 0;
        int missingCount = 0;

        for (RoleSkillRequirement req : role.getRequiredSkills()) {
            Skill skill = req.getSkill();
            SkillLevel currentLevel = studentSkills.getOrDefault(skill.getId(), SkillLevel.MISSING);
            SkillLevel requiredLevel = req.getRequiredLevel();

            int currentVal = currentLevel.getValue();
            int requiredVal = requiredLevel.getValue();
            int earned = Math.min(currentVal, requiredVal);
            int gap = Math.max(0, requiredVal - currentVal);

            earnedPoints += earned;
            totalRequiredPoints += requiredVal;

            double skillScore = requiredVal == 0 ? 100.0 : roundOneDecimal((double) earned / requiredVal * 100.0);

            String status;
            String priority;
            if (gap == 0) {
                status = "READY";
                priority = "COMPLETED";
                metCount++;
            } else if (currentVal == 0) {
                status = "MISSING";
                priority = "HIGH";
                missingCount++;
            } else {
                status = "PARTIAL";
                priority = gap >= 2 ? "HIGH" : "MEDIUM";
                partialCount++;
            }

            items.add(new SkillGapItemDto(
                    skill.getId(),
                    skill.getName(),
                    skill.getCategory(),
                    currentLevel,
                    currentVal,
                    requiredLevel,
                    requiredVal,
                    gap,
                    skillScore,
                    status,
                    priority,
                    req.getRationale()
            ));
        }

        double overallPercent = totalRequiredPoints == 0
                ? 100.0
                : roundOneDecimal((double) earnedPoints / totalRequiredPoints * 100.0);

        return new SkillGapAnalysisResponse(
                role.getId(),
                role.getName(),
                role.getSlug(),
                role.getShortDescription(),
                overallPercent,
                earnedPoints,
                totalRequiredPoints,
                items.size(),
                metCount,
                partialCount,
                missingCount,
                items
        );
    }

    private double roundOneDecimal(double value) {
        return Math.round(value * 10.0) / 10.0;
    }
}
