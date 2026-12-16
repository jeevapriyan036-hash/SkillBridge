package com.skillbridge.service;

import com.skillbridge.dto.auth.*;
import com.skillbridge.entity.CareerRole;
import com.skillbridge.entity.StudentProfile;
import com.skillbridge.entity.User;
import com.skillbridge.exception.DuplicateResourceException;
import com.skillbridge.exception.ResourceNotFoundException;
import com.skillbridge.repository.CareerRoleRepository;
import com.skillbridge.repository.StudentProfileRepository;
import com.skillbridge.repository.UserRepository;
import com.skillbridge.security.AuthUser;
import com.skillbridge.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final StudentProfileRepository profileRepository;
    private final CareerRoleRepository careerRoleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository,
                       StudentProfileRepository profileRepository,
                       CareerRoleRepository careerRoleRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtService jwtService) {
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
        this.careerRoleRepository = careerRoleRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateResourceException("An account with this email already exists.");
        }

        User user = new User(normalizedEmail, passwordEncoder.encode(request.password()));
        user = userRepository.save(user);

        StudentProfile profile = new StudentProfile(user, request.name().trim());
        profile.setCollege(trimToNull(request.college()));
        profile.setDegree(trimToNull(request.degree()));
        profile.setYearOfStudy(trimToNull(request.yearOfStudy()));

        if (request.targetCareerRoleId() != null) {
            CareerRole targetRole = careerRoleRepository.findById(request.targetCareerRoleId())
                    .orElseThrow(() -> new ResourceNotFoundException("Career role not found."));
            profile.setTargetCareerRole(targetRole);
        }

        profile = profileRepository.save(profile);
        AuthUser authUser = new AuthUser(user);
        String token = jwtService.generateToken(authUser);
        return new AuthResponse(token, "Bearer", toUserSummary(user, profile));
    }

    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(normalizedEmail, request.password())
        );

        AuthUser authUser = (AuthUser) authentication.getPrincipal();
        User user = userRepository.findById(authUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        StudentProfile profile = profileRepository.findByUserId(user.getId())
                .orElseGet(() -> profileRepository.save(new StudentProfile(user, normalizedEmail)));

        String token = jwtService.generateToken(authUser);
        return new AuthResponse(token, "Bearer", toUserSummary(user, profile));
    }

    public UserSummaryDto getCurrentUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        StudentProfile profile = profileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found."));
        return toUserSummary(user, profile);
    }

    private UserSummaryDto toUserSummary(User user, StudentProfile profile) {
        CareerRole role = profile.getTargetCareerRole();
        return new UserSummaryDto(
                user.getId(),
                user.getEmail(),
                profile.getName(),
                role != null ? role.getId() : null,
                role != null ? role.getName() : null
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
