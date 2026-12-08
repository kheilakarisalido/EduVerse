package com.csit321g3.agenda.eduverse.dto;

public record AchievementRequest(
        String name,
        String description,
        String icon,
        Integer xp,
        Double rewardCoins,
        String criteriaType,
        Integer criteriaThreshold
) {
}
