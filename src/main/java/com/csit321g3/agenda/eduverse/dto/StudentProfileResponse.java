package com.csit321g3.agenda.eduverse.dto;

public class StudentProfileResponse {
    private final Long studentId;
    private final String email;
    private final String displayName;
    private final Integer level;
    private final Long experience;

    public StudentProfileResponse(
            Long studentId,
            String email,
            String displayName,
            Integer level,
            Long experience
    ) {
        this.studentId = studentId;
        this.email = email;
        this.displayName = displayName;
        this.level = level;
        this.experience = experience;
    }

    public Long getStudentId() {
        return studentId;
    }

    public String getEmail() {
        return email;
    }

    public String getDisplayName() {
        return displayName;
    }

    public Integer getLevel() {
        return level;
    }

    public Long getExperience() {
        return experience;
    }
}
