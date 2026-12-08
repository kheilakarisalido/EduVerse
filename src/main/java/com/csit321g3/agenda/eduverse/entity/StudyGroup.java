package com.csit321g3.agenda.eduverse.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDateTime;

@Entity
@Table(name = "study_group")
public class StudyGroup {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "group_id")
    private Long groupId;

    @Column(name = "name")
    private String name;

    @Column(name = "course_code", length = 32)
    private String courseCode;

    @Column(name = "tagline", columnDefinition = "text")
    private String tagline;

    @Column(name = "visibility", length = 20, nullable = false)
    private String visibility = "CAMPUS";

    @Column(name = "is_campus_verified", nullable = false)
    private Boolean isCampusVerified = true;

    @Column(name = "is_live", nullable = false)
    private Boolean isLive = false;

    @Column(name = "session_title", length = 120)
    private String sessionTitle;

    @Column(name = "session_ends_at")
    private Instant sessionEndsAt;

    @Column(name = "theme_variant", length = 24, nullable = false)
    private String themeVariant = "plum";

    @Column(name = "invite_code", length = 16, unique = true)
    private String inviteCode;

    @Column(name = "group_streak")
    private Integer groupStreak;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "join_policy", length = 20, nullable = false)
    private String joinPolicy = "OPEN";

    @ManyToOne
    @JoinColumn(name = "campus_id")
    private Campus campus;

    @ManyToOne
    @JoinColumn(name = "created_by")
    private User createdBy;

    public StudyGroup() {
    }

    public Long getGroupId() { return groupId; }
    public void setGroupId(Long groupId) { this.groupId = groupId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCourseCode() { return courseCode; }
    public void setCourseCode(String courseCode) { this.courseCode = courseCode; }

    public String getTagline() { return tagline; }
    public void setTagline(String tagline) { this.tagline = tagline; }

    public String getVisibility() { return visibility; }
    public void setVisibility(String visibility) { this.visibility = visibility; }

    public Boolean getIsCampusVerified() { return isCampusVerified; }
    public void setIsCampusVerified(Boolean isCampusVerified) { this.isCampusVerified = isCampusVerified; }

    public Boolean getIsLive() { return isLive; }
    public void setIsLive(Boolean isLive) { this.isLive = isLive; }

    public String getSessionTitle() { return sessionTitle; }
    public void setSessionTitle(String sessionTitle) { this.sessionTitle = sessionTitle; }

    public Instant getSessionEndsAt() { return sessionEndsAt; }
    public void setSessionEndsAt(Instant sessionEndsAt) { this.sessionEndsAt = sessionEndsAt; }

    public String getThemeVariant() { return themeVariant; }
    public void setThemeVariant(String themeVariant) { this.themeVariant = themeVariant; }

    public String getInviteCode() { return inviteCode; }
    public void setInviteCode(String inviteCode) { this.inviteCode = inviteCode; }

    public Integer getGroupStreak() { return groupStreak; }
    public void setGroupStreak(Integer groupStreak) { this.groupStreak = groupStreak; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public Campus getCampus() { return campus; }
    public void setCampus(Campus campus) { this.campus = campus; }

    public User getCreatedBy() { return createdBy; }
    public void setCreatedBy(User createdBy) { this.createdBy = createdBy; }

    public String getJoinPolicy() { return joinPolicy; }
    public void setJoinPolicy(String joinPolicy) { this.joinPolicy = joinPolicy; }
}