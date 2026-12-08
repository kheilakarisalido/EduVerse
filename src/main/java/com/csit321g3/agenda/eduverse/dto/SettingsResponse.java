package com.csit321g3.agenda.eduverse.dto;

public record SettingsResponse(Profile profile, Security security, Notifications notifications) {

    public record Profile(
            String firstName,
            String lastName,
            String email,
            String mobileNumber,
            String gender,
            String schoolId,
            String address,
            String avatarUrl
    ) {
    }

    public record Security(boolean loginAlerts) {
    }

    public record Notifications(boolean enabled, boolean doNotDisturb, String dndStart, String dndEnd) {
    }
}
