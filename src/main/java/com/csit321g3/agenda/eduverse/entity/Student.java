package com.csit321g3.agenda.eduverse.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "student")
@PrimaryKeyJoinColumn(name = "userid")
public class Student extends User {

    @Column(name = "display_name")
    private String displayName;

    @Column(name = "coin_balance")
    private Double coinBalance;

    @Column(name = "daily_streak_count")
    private Integer dailyStreakCount;

    @Column(name = "last_study_date")
    private Instant lastStudyDate;

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public Double getCoinBalance() {
        return coinBalance;
    }

    public void setCoinBalance(Double coinBalance) {
        this.coinBalance = coinBalance;
    }

    public Integer getDailyStreakCount() {
        return dailyStreakCount;
    }

    public void setDailyStreakCount(Integer dailyStreakCount) {
        this.dailyStreakCount = dailyStreakCount;
    }

    public Instant getLastStudyDate() {
        return lastStudyDate;
    }

    public void setLastStudyDate(Instant lastStudyDate) {
        this.lastStudyDate = lastStudyDate;
    }
}