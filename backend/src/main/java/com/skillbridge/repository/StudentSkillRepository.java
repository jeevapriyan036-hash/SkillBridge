package com.skillbridge.repository;

import com.skillbridge.entity.StudentSkill;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StudentSkillRepository extends JpaRepository<StudentSkill, Long> {
    List<StudentSkill> findByStudentIdOrderBySkillNameAsc(Long userId);
    Optional<StudentSkill> findByIdAndStudentId(Long id, Long userId);
    boolean existsByStudentIdAndSkillId(Long userId, Long skillId);
}
