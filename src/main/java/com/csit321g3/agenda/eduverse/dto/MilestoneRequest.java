package com.csit321g3.agenda.eduverse.dto;

import java.time.LocalDate;

public class MilestoneRequest {
    private String title;
    private String description;
    private LocalDate targetDate;
    private Boolean completed;
    private Double rewardCoins;
    private Integer neededSessions;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getTargetDate() {
        return targetDate;
    }

    public void setTargetDate(LocalDate targetDate) {
        this.targetDate = targetDate;
    }

    public Boolean getCompleted() {
        return completed;
    }

    public void setCompleted(Boolean completed) {
        this.completed = completed;
    }

    public Double getRewardCoins() {
        return rewardCoins;
    }

    public void setRewardCoins(Double rewardCoins) {
        this.rewardCoins = rewardCoins;
    }

    public Integer getNeededSessions() {
        return neededSessions;
    }

    public void setNeededSessions(Integer neededSessions) {
        this.neededSessions = neededSessions;
    }
}
