package com.skillbridge.repository;

import com.skillbridge.entity.LearningStep;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LearningStepRepository extends JpaRepository<LearningStep, Long> {
    List<LearningStep> findBySkillIdInOrderBySkillIdAscStepOrderAsc(List<Long> skillIds);
    List<LearningStep> findBySkillIdOrderByStepOrderAsc(Long skillId);
}
