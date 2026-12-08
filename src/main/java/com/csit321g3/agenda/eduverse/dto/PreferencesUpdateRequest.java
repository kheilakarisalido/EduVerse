package com.csit321g3.agenda.eduverse.dto;

public record PreferencesUpdateRequest(
        Boolean loginAlerts,
        Boolean notificationsEnabled,
        Boolean doNotDisturb,
        String dndStart,
        String dndEnd
) {
}
