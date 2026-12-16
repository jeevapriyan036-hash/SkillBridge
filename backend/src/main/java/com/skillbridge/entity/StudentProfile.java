package com.skillbridge.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "student_profiles", uniqueConstraints = {
        @UniqueConstraint(name = "uk_profile_user", columnNames = "user_id")
})
public class StudentProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(length = 160)
    private String college;

    @Column(length = 120)
    private String degree;

    @Column(name = "year_of_study", length = 40)
    private String yearOfStudy;

    @Column(name = "technical_interests", length = 500)
    private String technicalInterests;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "target_career_role_id")
    private CareerRole targetCareerRole;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    public StudentProfile() {
    }

    public StudentProfile(User user, String name) {
        this.user = user;
        this.name = name;
        this.updatedAt = Instant.now();
    }

    @PreUpdate
    @PrePersist
    public void touch() {
        this.updatedAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCollege() {
        return college;
    }

    public void setCollege(String college) {
        this.college = college;
    }

    public String getDegree() {
        return degree;
    }

    public void setDegree(String degree) {
        this.degree = degree;
    }

    public String getYearOfStudy() {
        return yearOfStudy;
    }

    public void setYearOfStudy(String yearOfStudy) {
        this.yearOfStudy = yearOfStudy;
    }

    public String getTechnicalInterests() {
        return technicalInterests;
    }

    public void setTechnicalInterests(String technicalInterests) {
        this.technicalInterests = technicalInterests;
    }

    public CareerRole getTargetCareerRole() {
        return targetCareerRole;
    }

    public void setTargetCareerRole(CareerRole targetCareerRole) {
        this.targetCareerRole = targetCareerRole;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
