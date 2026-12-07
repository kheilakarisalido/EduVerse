package com.csit321g3.agenda.eduverse.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(
    name = "study_group_member",
    uniqueConstraints = @UniqueConstraint(name = "uq_study_group_member", columnNames = {"group_id", "userid"})
)
public class StudyGroupMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "member_id")
    private Long memberId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "group_id", nullable = false)
    private StudyGroup studyGroup;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "userid", nullable = false)
    private User user;

    @Column(name = "member_role", length = 20, nullable = false)
    private String memberRole = "MEMBER";

    @Column(name = "is_studying_now", nullable = false)
    private Boolean isStudyingNow = false;

    @Column(name = "joined_at", nullable = false)
    private Instant joinedAt = Instant.now();

    public Long getMemberId() { return memberId; }
    public void setMemberId(Long memberId) { this.memberId = memberId; }

    public StudyGroup getStudyGroup() { return studyGroup; }
    public void setStudyGroup(StudyGroup studyGroup) { this.studyGroup = studyGroup; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public String getMemberRole() { return memberRole; }
    public void setMemberRole(String memberRole) { this.memberRole = memberRole; }

    public Boolean getIsStudyingNow() { return isStudyingNow; }
    public void setIsStudyingNow(Boolean isStudyingNow) { this.isStudyingNow = isStudyingNow; }

    public Instant getJoinedAt() { return joinedAt; }
    public void setJoinedAt(Instant joinedAt) { this.joinedAt = joinedAt; }
}