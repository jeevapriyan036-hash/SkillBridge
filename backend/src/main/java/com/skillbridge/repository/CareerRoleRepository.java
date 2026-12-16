package com.skillbridge.repository;

import com.skillbridge.entity.CareerRole;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CareerRoleRepository extends JpaRepository<CareerRole, Long> {
    @EntityGraph(attributePaths = {"requiredSkills", "requiredSkills.skill"})
    List<CareerRole> findAllByOrderByIdAsc();

    @EntityGraph(attributePaths = {"requiredSkills", "requiredSkills.skill"})
    Optional<CareerRole> findWithSkillsById(Long id);

    Optional<CareerRole> findBySlug(String slug);
}
