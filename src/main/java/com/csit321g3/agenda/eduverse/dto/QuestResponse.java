package com.csit321g3.agenda.eduverse.dto;

import java.time.Instant;

public class QuestResponse {
    private final Long questId;
    private final Instant createdAt;
    private final Long studentId;
    private final String name;
    private final String description;
    private final String subject;
    private final String chapter;
    private final String priority;
    private final String due;
    private final String status;
    private final boolean xpAwarded;

    public QuestResponse(
            Long questId,
            Instant createdAt,
            Long studentId,
            String name,
            String description,
            String subject,
            String chapter,
            String priority,
            String due,
            String status,
            boolean xpAwarded
    ) {
        this.questId = questId;
        this.createdAt = createdAt;
        this.studentId = studentId;
        this.name = name;
        this.description = description;
        this.subject = subject;
        this.chapter = chapter;
        this.priority = priority;
        this.due = due;
        this.status = status;
        this.xpAwarded = xpAwarded;
    }

    public Long getQuestId() {
        return questId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Long getStudentId() {
        return studentId;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getSubject() {
        return subject;
    }

    public String getChapter() {
        return chapter;
    }

    public String getPriority() {
        return priority;
    }

    public String getDue() {
        return due;
    }

    public String getStatus() {
        return status;
    }

    public boolean isXpAwarded() {
        return xpAwarded;
    }
}
