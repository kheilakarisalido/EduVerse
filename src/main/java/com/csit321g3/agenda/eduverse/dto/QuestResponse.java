package com.csit321g3.agenda.eduverse.dto;

import java.time.Instant;

public class QuestResponse {
    private final Long questId;
    private final Instant createdAt;
    private final Long studentId;
    private final String name;
    private final String description;

    public QuestResponse(Long questId, Instant createdAt, Long studentId, String name, String description) {
        this.questId = questId;
        this.createdAt = createdAt;
        this.studentId = studentId;
        this.name = name;
        this.description = description;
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
}
