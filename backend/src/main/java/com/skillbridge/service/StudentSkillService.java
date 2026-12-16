package com.skillbridge.service;

import com.skillbridge.dto.skill.AddStudentSkillRequest;
import com.skillbridge.dto.skill.StudentSkillDto;
import com.skillbridge.dto.skill.UpdateStudentSkillRequest;
import com.skillbridge.entity.Skill;
import com.skillbridge.entity.SkillLevel;
import com.skillbridge.entity.StudentSkill;
import com.skillbridge.entity.User;
import com.skillbridge.exception.BadRequestException;
import com.skillbridge.exception.DuplicateResourceException;
import com.skillbridge.exception.ResourceNotFoundException;
import com.skillbridge.repository.SkillRepository;
import com.skillbridge.repository.StudentSkillRepository;
import com.skillbridge.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StudentSkillService {

    private final StudentSkillRepository studentSkillRepository;
    private final SkillRepository skillRepository;
    private final UserRepository userRepository;

    public StudentSkillService(StudentSkillRepository studentSkillRepository,
                               SkillRepository skillRepository,
                               UserRepository userRepository) {
        this.studentSkillRepository = studentSkillRepository;
        this.skillRepository = skillRepository;
        this.userRepository = userRepository;
    }

    public List<StudentSkillDto> getStudentSkills(Long userId) {
        return studentSkillRepository.findByStudentIdOrderBySkillNameAsc(userId)
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public StudentSkillDto addSkill(Long userId, AddStudentSkillRequest request) {
        validateAssessmentLevel(request.level());

        if (studentSkillRepository.existsByStudentIdAndSkillId(userId, request.skillId())) {
            throw new DuplicateResourceException("This skill is already in your assessment. Update its level instead.");
        }

        User student = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        Skill skill = skillRepository.findById(request.skillId())
                .orElseThrow(() -> new ResourceNotFoundException("Selected skill was not found."));

        StudentSkill saved = studentSkillRepository.save(new StudentSkill(student, skill, request.level()));
        return toDto(saved);
    }

    @Transactional
    public StudentSkillDto updateSkill(Long userId, Long studentSkillId, UpdateStudentSkillRequest request) {
        validateAssessmentLevel(request.level());

        StudentSkill existing = studentSkillRepository.findByIdAndStudentId(studentSkillId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Skill assessment entry not found."));
        existing.setLevel(request.level());
        StudentSkill saved = studentSkillRepository.save(existing);
        return toDto(saved);
    }

    @Transactional
    public void deleteSkill(Long userId, Long studentSkillId) {
        StudentSkill existing = studentSkillRepository.findByIdAndStudentId(studentSkillId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Skill assessment entry not found."));
        studentSkillRepository.delete(existing);
    }

    private void validateAssessmentLevel(SkillLevel level) {
        if (level == null || level == SkillLevel.MISSING) {
            throw new BadRequestException("Skill assessment level must be BEGINNER, INTERMEDIATE, or ADVANCED.");
        }
    }

    private StudentSkillDto toDto(StudentSkill ss) {
        return new StudentSkillDto(
                ss.getId(),
                ss.getSkill().getId(),
                ss.getSkill().getName(),
                ss.getSkill().getCategory(),
                ss.getSkill().getDescription(),
                ss.getLevel(),
                ss.getLevel().getValue(),
                ss.getUpdatedAt()
        );
    }
}
