package com.skillbridge.service;

import com.skillbridge.dto.analysis.SkillGapAnalysisResponse;
import com.skillbridge.dto.analysis.SkillGapItemDto;
import com.skillbridge.dto.roadmap.*;
import com.skillbridge.entity.*;
import com.skillbridge.exception.ResourceNotFoundException;
import com.skillbridge.repository.LearningStepRepository;
import com.skillbridge.repository.StudentRoadmapProgressRepository;
import com.skillbridge.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class RoadmapService {

    private final SkillGapService skillGapService;
    private final LearningStepRepository learningStepRepository;
    private final StudentRoadmapProgressRepository progressRepository;
    private final UserRepository userRepository;

    public RoadmapService(SkillGapService skillGapService,
                          LearningStepRepository learningStepRepository,
                          StudentRoadmapProgressRepository progressRepository,
                          UserRepository userRepository) {
        this.skillGapService = skillGapService;
        this.learningStepRepository = learningStepRepository;
        this.progressRepository = progressRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public RoadmapResponse getPersonalizedRoadmap(Long userId, Long optionalRoleId) {
        SkillGapAnalysisResponse gapAnalysis = skillGapService.analyzeGap(userId, optionalRoleId);

        List<SkillGapItemDto> gapItems = gapAnalysis.items().stream()
                .filter(item -> item.gap() > 0)
                .sorted(Comparator
                        .comparingInt(SkillGapItemDto::currentValue)
                        .thenComparing(Comparator.comparingInt(SkillGapItemDto::gap).reversed()))
                .toList();

        if (gapItems.isEmpty()) {
            return new RoadmapResponse(
                    gapAnalysis.roleId(),
                    gapAnalysis.roleName(),
                    gapAnalysis.overallReadinessPercent(),
                    100.0,
                    0,
                    0,
                    0,
                    0,
                    0,
                    List.of()
            );
        }

        List<Long> skillIds = gapItems.stream().map(SkillGapItemDto::skillId).toList();
        Map<Long, List<LearningStep>> stepsBySkill = learningStepRepository
                .findBySkillIdInOrderBySkillIdAscStepOrderAsc(skillIds)
                .stream()
                .collect(Collectors.groupingBy(step -> step.getSkill().getId()));

        Map<Long, StudentRoadmapProgress> progressByStepId = progressRepository.findByStudentId(userId)
                .stream()
                .collect(Collectors.toMap(p -> p.getLearningStep().getId(), p -> p));

        List<RoadmapSkillGroupDto> groups = new ArrayList<>();
        int totalHours = 0;
        int remainingHours = 0;
        int totalSteps = 0;
        int completedSteps = 0;
        int inProgressSteps = 0;

        for (SkillGapItemDto item : gapItems) {
            List<LearningStep> allSkillSteps = stepsBySkill.getOrDefault(item.skillId(), List.of());
            List<LearningStep> relevantSteps = allSkillSteps.stream()
                    .filter(step -> step.getTargetLevel().getValue() > item.currentValue()
                            && step.getTargetLevel().getValue() <= item.requiredValue())
                    .toList();

            if (relevantSteps.isEmpty()) {
                relevantSteps = allSkillSteps.stream()
                        .filter(step -> step.getTargetLevel().getValue() <= item.requiredValue())
                        .toList();
            }

            List<RoadmapStepDto> stepDtos = new ArrayList<>();
            int groupHours = 0;
            int groupCompleted = 0;

            for (LearningStep step : relevantSteps) {
                StudentRoadmapProgress progress = progressByStepId.get(step.getId());
                RoadmapStatus status = progress != null ? progress.getStatus() : RoadmapStatus.NOT_STARTED;

                totalSteps++;
                totalHours += step.getEstimatedHours();
                groupHours += step.getEstimatedHours();

                if (status == RoadmapStatus.COMPLETED) {
                    completedSteps++;
                    groupCompleted++;
                } else {
                    remainingHours += step.getEstimatedHours();
                    if (status == RoadmapStatus.IN_PROGRESS) {
                        inProgressSteps++;
                    }
                }

                stepDtos.add(new RoadmapStepDto(
                        step.getId(),
                        item.skillId(),
                        item.skillName(),
                        step.getTargetLevel(),
                        step.getStepOrder(),
                        step.getTitle(),
                        step.getResourceType(),
                        step.getProvider(),
                        step.getResourceUrl(),
                        step.getEstimatedHours(),
                        step.getDescription(),
                        status,
                        progress != null ? progress.getNotes() : null,
                        progress != null ? progress.getUpdatedAt() : null
                ));
            }

            int phaseNumber = item.currentLevel() == SkillLevel.MISSING ? 1 : 2;
            String phaseTitle = phaseNumber == 1
                    ? "Phase 1 · Missing Core Foundations"
                    : "Phase 2 · Level Up to Target Proficiency";

            groups.add(new RoadmapSkillGroupDto(
                    item.skillId(),
                    item.skillName(),
                    item.skillCategory(),
                    item.currentLevel(),
                    item.requiredLevel(),
                    item.gap(),
                    item.priority(),
                    phaseNumber,
                    phaseTitle,
                    groupHours,
                    groupCompleted,
                    stepDtos.size(),
                    stepDtos
            ));
        }

        double completionPercent = totalSteps == 0
                ? 100.0
                : Math.round(((double) completedSteps / totalSteps * 100.0) * 10.0) / 10.0;

        return new RoadmapResponse(
                gapAnalysis.roleId(),
                gapAnalysis.roleName(),
                gapAnalysis.overallReadinessPercent(),
                completionPercent,
                totalHours,
                remainingHours,
                totalSteps,
                completedSteps,
                inProgressSteps,
                groups
        );
    }

    @Transactional
    public RoadmapStepDto updateStepProgress(Long userId, Long stepId, UpdateRoadmapProgressRequest request) {
        User student = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        LearningStep step = learningStepRepository.findById(stepId)
                .orElseThrow(() -> new ResourceNotFoundException("Learning step not found."));

        StudentRoadmapProgress progress = progressRepository.findByStudentIdAndLearningStepId(userId, stepId)
                .orElseGet(() -> new StudentRoadmapProgress(student, step, request.status(), null));

        progress.setStatus(request.status());
        if (request.notes() != null) {
            String trimmed = request.notes().trim();
            progress.setNotes(trimmed.isEmpty() ? null : trimmed);
        }

        progress = progressRepository.save(progress);

        return new RoadmapStepDto(
                step.getId(),
                step.getSkill().getId(),
                step.getSkill().getName(),
                step.getTargetLevel(),
                step.getStepOrder(),
                step.getTitle(),
                step.getResourceType(),
                step.getProvider(),
                step.getResourceUrl(),
                step.getEstimatedHours(),
                step.getDescription(),
                progress.getStatus(),
                progress.getNotes(),
                progress.getUpdatedAt()
        );
    }
}
