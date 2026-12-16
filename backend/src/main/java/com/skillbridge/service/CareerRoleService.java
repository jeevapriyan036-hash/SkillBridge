package com.skillbridge.service;

import com.skillbridge.dto.role.CareerRoleDto;
import com.skillbridge.dto.role.RoleSkillRequirementDto;
import com.skillbridge.dto.role.SkillDto;
import com.skillbridge.entity.CareerRole;
import com.skillbridge.exception.ResourceNotFoundException;
import com.skillbridge.repository.CareerRoleRepository;
import com.skillbridge.repository.SkillRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CareerRoleService {

    private final CareerRoleRepository careerRoleRepository;
    private final SkillRepository skillRepository;

    public CareerRoleService(CareerRoleRepository careerRoleRepository, SkillRepository skillRepository) {
        this.careerRoleRepository = careerRoleRepository;
        this.skillRepository = skillRepository;
    }

    @Transactional(readOnly = true)
    public List<CareerRoleDto> getAllRoles() {
        return careerRoleRepository.findAllByOrderByIdAsc()
                .stream()
                .map(this::toRoleDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public CareerRoleDto getRoleById(Long id) {
        CareerRole role = careerRoleRepository.findWithSkillsById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Career role not found."));
        return toRoleDto(role);
    }

    @Transactional(readOnly = true)
    public List<SkillDto> getAllSkills() {
        return skillRepository.findAllByOrderByCategoryAscNameAsc()
                .stream()
                .map(s -> new SkillDto(s.getId(), s.getName(), s.getCategory(), s.getDescription()))
                .toList();
    }

    private CareerRoleDto toRoleDto(CareerRole role) {
        List<RoleSkillRequirementDto> reqs = role.getRequiredSkills()
                .stream()
                .map(r -> new RoleSkillRequirementDto(
                        r.getSkill().getId(),
                        r.getSkill().getName(),
                        r.getSkill().getCategory(),
                        r.getRequiredLevel(),
                        r.getRequiredLevel().getValue(),
                        r.getImportanceOrder(),
                        r.getRationale()
                ))
                .toList();

        return new CareerRoleDto(
                role.getId(),
                role.getName(),
                role.getSlug(),
                role.getShortDescription(),
                role.getOverview(),
                role.getDemandTag(),
                reqs.size(),
                reqs
        );
    }
}
