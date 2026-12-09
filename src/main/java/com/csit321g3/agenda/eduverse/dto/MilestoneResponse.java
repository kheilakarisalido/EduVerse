package com.csit321g3.agenda.eduverse.dto;

import java.time.Instant;
import java.time.LocalDate;

public class MilestoneResponse {
    private final Long milestoneId;
    private final Long studentId;
    private final String title;
    private final String description;
    private final LocalDate targetDate;
    private final boolean completed;
    private final Instant completedAt;
    private final Double rewardCoins;
    private final Integer neededSessions;
    private final long progressSessions;

    public MilestoneResponse(
            Long milestoneId,
            Long studentId,
            String title,
            String description,
            LocalDate targetDate,
            boolean completed,
            Instant completedAt,
            Double rewardCoins,
            Integer neededSessions,
            long progressSessions
    ) {
        this.milestoneId = milestoneId;
        this.studentId = studentId;
        this.title = title;
        this.description = description;
        this.targetDate = targetDate;
        this.completed = completed;
        this.completedAt = completedAt;
        this.rewardCoins = rewardCoins;
        this.neededSessions = neededSessions;
        this.progressSessions = progressSessions;
    }

    public Long getMilestoneId() {
        return milestoneId;
    }

    public Long getStudentId() {
        return studentId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public LocalDate getTargetDate() {
        return targetDate;
    }

    public boolean isCompleted() {
        return completed;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }

    public Double getRewardCoins() {
        return rewardCoins;
    }

    public Integer getNeededSessions() {
        return neededSessions;
    }

    public long getProgressSessions() {
        return progressSessions;
    }
}
