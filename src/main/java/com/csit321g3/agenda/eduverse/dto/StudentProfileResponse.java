package com.csit321g3.agenda.eduverse.dto;

public class StudentProfileResponse {
    private final Long studentId;
    private final String email;
    private final String displayName;

    public StudentProfileResponse(Long studentId, String email, String displayName) {
        this.studentId = studentId;
        this.email = email;
        this.displayName = displayName;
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
}
