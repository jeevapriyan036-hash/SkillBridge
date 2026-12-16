package com.skillbridge.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "student_roadmap_progress", uniqueConstraints = {
        @UniqueConstraint(name = "uk_student_learning_step", columnNames = {"user_id", "learning_step_id"})
})
public class StudentRoadmapProgress {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User student;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "learning_step_id", nullable = false)
    private LearningStep learningStep;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RoadmapStatus status = RoadmapStatus.NOT_STARTED;

    @Column(length = 400)
    private String notes;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    public StudentRoadmapProgress() {
    }

    public StudentRoadmapProgress(User student, LearningStep learningStep, RoadmapStatus status, String notes) {
        this.student = student;
        this.learningStep = learningStep;
        this.status = status;
        this.notes = notes;
        this.updatedAt = Instant.now();
    }

    @PrePersist
    @PreUpdate
    public void touch() {
        this.updatedAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public User getStudent() {
        return student;
    }

    public void setStudent(User student) {
        this.student = student;
    }

    public LearningStep getLearningStep() {
        return learningStep;
    }

    public void setLearningStep(LearningStep learningStep) {
        this.learningStep = learningStep;
    }

    public RoadmapStatus getStatus() {
        return status;
    }

    public void setStatus(RoadmapStatus status) {
        this.status = status;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
