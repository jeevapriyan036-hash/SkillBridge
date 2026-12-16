package com.skillbridge.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "role_skill_requirements", uniqueConstraints = {
        @UniqueConstraint(name = "uk_role_skill", columnNames = {"career_role_id", "skill_id"})
})
public class RoleSkillRequirement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "career_role_id", nullable = false)
    private CareerRole careerRole;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "skill_id", nullable = false)
    private Skill skill;

    @Enumerated(EnumType.STRING)
    @Column(name = "required_level", nullable = false, length = 20)
    private SkillLevel requiredLevel;

    @Column(name = "importance_order", nullable = false)
    private int importanceOrder = 1;

    @Column(length = 300)
    private String rationale;

    public RoleSkillRequirement() {
    }

    public RoleSkillRequirement(CareerRole careerRole, Skill skill, SkillLevel requiredLevel, int importanceOrder, String rationale) {
        this.careerRole = careerRole;
        this.skill = skill;
        this.requiredLevel = requiredLevel;
        this.importanceOrder = importanceOrder;
        this.rationale = rationale;
    }

    public Long getId() {
        return id;
    }

    public CareerRole getCareerRole() {
        return careerRole;
    }

    public void setCareerRole(CareerRole careerRole) {
        this.careerRole = careerRole;
    }

    public Skill getSkill() {
        return skill;
    }

    public void setSkill(Skill skill) {
        this.skill = skill;
    }

    public SkillLevel getRequiredLevel() {
        return requiredLevel;
    }

    public void setRequiredLevel(SkillLevel requiredLevel) {
        this.requiredLevel = requiredLevel;
    }

    public int getImportanceOrder() {
        return importanceOrder;
    }

    public void setImportanceOrder(int importanceOrder) {
        this.importanceOrder = importanceOrder;
    }

    public String getRationale() {
        return rationale;
    }

    public void setRationale(String rationale) {
        this.rationale = rationale;
    }
}
