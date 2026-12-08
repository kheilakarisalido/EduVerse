package com.csit321g3.agenda.eduverse.dto;

public record CollectAchievementResponse(
        AchievementResponse achievement,
        long experience,
        int level,
        double coinBalance
) {
}
