package com.csit321g3.agenda.eduverse.dto;

/**
 * status is "locked", "collectable" or "earned" for students, and null for admins.
 * progress / criteriaThreshold let the page show e.g. "2 / 4".
 */
public record AchievementResponse(
        Long id,
        String name,
        String description,
        String icon,
        int xp,
        double rewardCoins,
        String criteriaType,
        int criteriaThreshold,
        String status,
        long progress,
        String earnedAt
) {
}
