package com.csit321g3.agenda.eduverse.entity;

public enum AchievementCriteria {
    NONE,
    QUESTS_CREATED,
    MILESTONES_COMPLETED,
    STUDY_GROUPS_JOINED,
    FOCUS_SESSIONS,
    STREAK_DAYS,
    LEVEL_REACHED;

    public static AchievementCriteria from(String value) {
        if (value == null || value.isBlank()) {
            return NONE;
        }
        return AchievementCriteria.valueOf(value.trim().toUpperCase());
    }
}
