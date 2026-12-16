package com.skillbridge.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "career_roles", uniqueConstraints = {
        @UniqueConstraint(name = "uk_career_roles_slug", columnNames = "slug"),
        @UniqueConstraint(name = "uk_career_roles_name", columnNames = "name")
})
public class CareerRole {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 80)
    private String slug;

    @Column(name = "short_description", nullable = false, length = 300)
    private String shortDescription;

    @Column(length = 1000)
    private String overview;

    @Column(name = "demand_tag", length = 60)
    private String demandTag;

    @OneToMany(mappedBy = "careerRole", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("importanceOrder ASC")
    private List<RoleSkillRequirement> requiredSkills = new ArrayList<>();

    public CareerRole() {
    }

    public CareerRole(String name, String slug, String shortDescription, String overview, String demandTag) {
        this.name = name;
        this.slug = slug;
        this.shortDescription = shortDescription;
        this.overview = overview;
        this.demandTag = demandTag;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }

    public String getShortDescription() {
        return shortDescription;
    }

    public void setShortDescription(String shortDescription) {
        this.shortDescription = shortDescription;
    }

    public String getOverview() {
        return overview;
    }

    public void setOverview(String overview) {
        this.overview = overview;
    }

    public String getDemandTag() {
        return demandTag;
    }

    public void setDemandTag(String demandTag) {
        this.demandTag = demandTag;
    }

    public List<RoleSkillRequirement> getRequiredSkills() {
        return requiredSkills;
    }
}
