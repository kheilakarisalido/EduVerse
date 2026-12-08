package com.csit321g3.agenda.eduverse.entity;

import jakarta.persistence.*;
import java.time.Instant;

/** An achievement a student has collected. */
@Entity
@Table(
    name = "student_achievement",
    uniqueConstraints = @UniqueConstraint(
        name = "uq_student_achievement",
        columnNames = {"student_id", "achievement_id"}
    )
)
public class StudentAchievement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "student_achievement_id")
    private Long studentAchievementId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "achievement_id", nullable = false)
    private Achievement achievement;

    @Column(name = "collected_at", nullable = false)
    private Instant collectedAt;

    public Long getStudentAchievementId() { return studentAchievementId; }
    public void setStudentAchievementId(Long id) { this.studentAchievementId = id; }

    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }

    public Achievement getAchievement() { return achievement; }
    public void setAchievement(Achievement achievement) { this.achievement = achievement; }

    public Instant getCollectedAt() { return collectedAt; }
    public void setCollectedAt(Instant collectedAt) { this.collectedAt = collectedAt; }
}
