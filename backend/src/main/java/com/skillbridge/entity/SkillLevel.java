package com.skillbridge.entity;

/**
 * Proficiency levels used for both student skill assessments and role requirements.
 * Numeric values align with the Skill Gap Analysis specification:
 * Missing = 0, Beginner = 1, Intermediate = 2, Advanced = 3.
 */
public enum SkillLevel {
    MISSING(0, "Missing"),
    BEGINNER(1, "Beginner"),
    INTERMEDIATE(2, "Intermediate"),
    ADVANCED(3, "Advanced");

    private final int value;
    private final String label;

    SkillLevel(int value, String label) {
        this.value = value;
        this.label = label;
    }

    public int getValue() {
        return value;
    }

    public String getLabel() {
        return label;
    }
}
