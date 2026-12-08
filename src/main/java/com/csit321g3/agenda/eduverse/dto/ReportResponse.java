package com.csit321g3.agenda.eduverse.dto;

import java.util.List;

public record ReportResponse(
        String period,
        long totalStudents,
        long activeStudents,
        long focusSessions,
        long collectedAchievements,
        List<String> labels,
        List<Long> active,
        List<Long> sessions,
        List<AchievementStat> achievementStats
) {
    public record AchievementStat(String name, long collected) {
    }
}
