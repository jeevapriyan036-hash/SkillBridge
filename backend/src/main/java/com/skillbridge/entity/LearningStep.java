package com.skillbridge.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "learning_steps")
public class LearningStep {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "skill_id", nullable = false)
    private Skill skill;

    @Enumerated(EnumType.STRING)
    @Column(name = "target_level", nullable = false, length = 20)
    private SkillLevel targetLevel;

    @Column(name = "step_order", nullable = false)
    private int stepOrder;

    @Column(nullable = false, length = 160)
    private String title;

    @Column(name = "resource_type", nullable = false, length = 40)
    private String resourceType; // COURSE, DOCS, PROJECT, PRACTICE

    @Column(nullable = false, length = 80)
    private String provider;

    @Column(name = "resource_url", nullable = false, length = 400)
    private String resourceUrl;

    @Column(name = "estimated_hours", nullable = false)
    private int estimatedHours;

    @Column(nullable = false, length = 500)
    private String description;

    public LearningStep() {
    }

    public LearningStep(Skill skill, SkillLevel targetLevel, int stepOrder, String title,
                        String resourceType, String provider, String resourceUrl,
                        int estimatedHours, String description) {
        this.skill = skill;
        this.targetLevel = targetLevel;
        this.stepOrder = stepOrder;
        this.title = title;
        this.resourceType = resourceType;
        this.provider = provider;
        this.resourceUrl = resourceUrl;
        this.estimatedHours = estimatedHours;
        this.description = description;
    }

    public Long getId() {
        return id;
    }

    public Skill getSkill() {
        return skill;
    }

    public void setSkill(Skill skill) {
        this.skill = skill;
    }

    public SkillLevel getTargetLevel() {
        return targetLevel;
    }

    public void setTargetLevel(SkillLevel targetLevel) {
        this.targetLevel = targetLevel;
    }

    public int getStepOrder() {
        return stepOrder;
    }

    public void setStepOrder(int stepOrder) {
        this.stepOrder = stepOrder;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getResourceType() {
        return resourceType;
    }

    public void setResourceType(String resourceType) {
        this.resourceType = resourceType;
    }

    public String getProvider() {
        return provider;
    }

    public void setProvider(String provider) {
        this.provider = provider;
    }

    public String getResourceUrl() {
        return resourceUrl;
    }

    public void setResourceUrl(String resourceUrl) {
        this.resourceUrl = resourceUrl;
    }

    public int getEstimatedHours() {
        return estimatedHours;
    }

    public void setEstimatedHours(int estimatedHours) {
        this.estimatedHours = estimatedHours;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
