package com.csit321g3.agenda.eduverse.dto;

public record AdminResponse(
        Long userid,
        String email,
        String role,
        Long campusId,
        String createdAt,
        String lastLoginTime
) {
}
