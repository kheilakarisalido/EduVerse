package com.csit321g3.agenda.eduverse.dto;

import java.time.Instant;
import java.util.List;

public class StudyGroupResponse {
    private Long id;
    private String code;
    private String badge;
    private String title;
    private String tagline;
    private long members;
    private long studyingNowCount;
    private String statusText;
    private boolean isLive;
    private boolean isJoined;
    private String variant;
    private String visibility;
    private String inviteCode;
    private String sessionTitle;
    private Instant sessionEndsAt;
    private List<String> activeScholars;
    private String hostName;
    private String joinPolicy;

    public StudyGroupResponse(
            Long id,
            String code,
            String badge,
            String title,
            String tagline,
            long members,
            long studyingNowCount,
            String statusText,
            boolean isLive,
            boolean isJoined,
            String variant,
            String visibility,
            String inviteCode,
            String sessionTitle,
            Instant sessionEndsAt,
            List<String> activeScholars,
            String hostName,
            String joinPolicy
    ) {
        this.id = id;
        this.code = code;
        this.badge = badge;
        this.title = title;
        this.tagline = tagline;
        this.members = members;
        this.studyingNowCount = studyingNowCount;
        this.statusText = statusText;
        this.isLive = isLive;
        this.isJoined = isJoined;
        this.variant = variant;
        this.visibility = visibility;
        this.inviteCode = inviteCode;
        this.sessionTitle = sessionTitle;
        this.sessionEndsAt = sessionEndsAt;
        this.activeScholars = activeScholars;
        this.hostName = hostName;
        this.joinPolicy = joinPolicy;
    }

    public Long getId() { return id; }
    public String getCode() { return code; }
    public String getBadge() { return badge; }
    public String getTitle() { return title; }
    public String getTagline() { return tagline; }
    public long getMembers() { return members; }
    public long getStudyingNowCount() { return studyingNowCount; }
    public String getStatusText() { return statusText; }
    public boolean getIsLive() { return isLive; }
    public boolean getIsJoined() { return isJoined; }
    public String getVariant() { return variant; }
    public String getVisibility() { return visibility; }
    public String getInviteCode() { return inviteCode; }
    public String getSessionTitle() { return sessionTitle; }
    public Instant getSessionEndsAt() { return sessionEndsAt; }
    public List<String> getActiveScholars() { return activeScholars; }
    public String getHostName() { return hostName; }
    public String getJoinPolicy() { return joinPolicy; }
    public record MemberSummary(Long id, String name, String role, String status) {}
}