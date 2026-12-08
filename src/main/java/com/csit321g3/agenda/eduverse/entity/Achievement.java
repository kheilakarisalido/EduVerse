package com.csit321g3.agenda.eduverse.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "achievement")
public class Achievement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "achievement_id")
    private Long achievementId;

    @Column(name = "achievement_name", nullable = false)
    private String achievementName;

    @Column(name = "description", columnDefinition = "text")
    private String description;

    // Image URL or a data: URL uploaded from the admin form.
    @Column(name = "icon", columnDefinition = "text")
    private String icon;

    @Column(name = "xp_reward")
    private Integer xpReward;

    @Column(name = "reward_coins")
    private Double rewardCoins;

    // One of AchievementCriteria; null means anyone can collect it.
    @Column(name = "criteria_type", length = 40)
    private String criteriaType;

    @Column(name = "criteria_threshold")
    private Integer criteriaThreshold;

    @Column(name = "created_at")
    private Instant createdAt;

    public Long getAchievementId() { return achievementId; }
    public void setAchievementId(Long achievementId) { this.achievementId = achievementId; }

    public String getAchievementName() { return achievementName; }
    public void setAchievementName(String achievementName) { this.achievementName = achievementName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }

    public Integer getXpReward() { return xpReward; }
    public void setXpReward(Integer xpReward) { this.xpReward = xpReward; }

    public Double getRewardCoins() { return rewardCoins; }
    public void setRewardCoins(Double rewardCoins) { this.rewardCoins = rewardCoins; }

    public String getCriteriaType() { return criteriaType; }
    public void setCriteriaType(String criteriaType) { this.criteriaType = criteriaType; }

    public Integer getCriteriaThreshold() { return criteriaThreshold; }
    public void setCriteriaThreshold(Integer criteriaThreshold) { this.criteriaThreshold = criteriaThreshold; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
