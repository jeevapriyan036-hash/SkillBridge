package com.skillbridge.repository;

import com.skillbridge.entity.StudentRoadmapProgress;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StudentRoadmapProgressRepository extends JpaRepository<StudentRoadmapProgress, Long> {
    List<StudentRoadmapProgress> findByStudentId(Long userId);
    Optional<StudentRoadmapProgress> findByStudentIdAndLearningStepId(Long userId, Long learningStepId);
}
