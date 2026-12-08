package com.csit321g3.agenda.eduverse.dto;

public record ProfileUpdateRequest(
        String firstName,
        String lastName,
        String mobileNumber,
        String gender,
        String schoolId,
        String address,
        String avatarUrl
) {
}
