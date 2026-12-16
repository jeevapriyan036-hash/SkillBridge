package com.skillbridge.service;

import com.skillbridge.dto.profile.ProfileResponse;
import com.skillbridge.dto.profile.UpdateProfileRequest;
import com.skillbridge.entity.CareerRole;
import com.skillbridge.entity.StudentProfile;
import com.skillbridge.entity.User;
import com.skillbridge.exception.ResourceNotFoundException;
import com.skillbridge.repository.CareerRoleRepository;
import com.skillbridge.repository.StudentProfileRepository;
import com.skillbridge.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProfileService {

    private final StudentProfileRepository profileRepository;
    private final UserRepository userRepository;
    private final CareerRoleRepository careerRoleRepository;

    public ProfileService(StudentProfileRepository profileRepository,
                          UserRepository userRepository,
                          CareerRoleRepository careerRoleRepository) {
        this.profileRepository = profileRepository;
        this.userRepository = userRepository;
        this.careerRoleRepository = careerRoleRepository;
    }

    public ProfileResponse getProfile(Long userId) {
        StudentProfile profile = profileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found."));
        return toResponse(profile);
    }

    @Transactional
    public ProfileResponse updateProfile(Long userId, UpdateProfileRequest request) {
        StudentProfile profile = profileRepository.findByUserId(userId)
                .orElseGet(() -> {
                    User user = userRepository.findById(userId)
                            .orElseThrow(() -> new ResourceNotFoundException("User not found."));
                    return new StudentProfile(user, request.name().trim());
                });

        profile.setName(request.name().trim());
        profile.setCollege(trimToNull(request.college()));
        profile.setDegree(trimToNull(request.degree()));
        profile.setYearOfStudy(trimToNull(request.yearOfStudy()));
        profile.setTechnicalInterests(trimToNull(request.technicalInterests()));

        if (request.targetCareerRoleId() != null) {
            CareerRole role = careerRoleRepository.findById(request.targetCareerRoleId())
                    .orElseThrow(() -> new ResourceNotFoundException("Selected career role was not found."));
            profile.setTargetCareerRole(role);
        } else {
            profile.setTargetCareerRole(null);
        }

        profile = profileRepository.save(profile);
        return toResponse(profile);
    }

    private ProfileResponse toResponse(StudentProfile profile) {
        CareerRole role = profile.getTargetCareerRole();
        return new ProfileResponse(
                profile.getUser().getId(),
                profile.getUser().getEmail(),
                profile.getName(),
                profile.getCollege(),
                profile.getDegree(),
                profile.getYearOfStudy(),
                profile.getTechnicalInterests(),
                role != null ? role.getId() : null,
                role != null ? role.getName() : null,
                role != null ? role.getSlug() : null
        );
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
