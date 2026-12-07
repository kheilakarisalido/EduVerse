package com.csit321g3.agenda.eduverse.dto;

public class AuthResponse {
    private Long userid;
    private String email;
    private String role;
    private String displayName;
    private Long campusId;

    public AuthResponse(Long userid, String email, String role, String displayName, Long campusId) {
        this.userid = userid;
        this.email = email;
        this.role = role;
        this.displayName = displayName;
        this.campusId = campusId;
    }

    public Long getUserid() {
        return userid;
    }

    public String getEmail() {
        return email;
    }

    public String getRole() {
        return role;
    }

    public String getDisplayName() {
        return displayName;
    }

    public Long getCampusId() {
        return campusId;
    }
}