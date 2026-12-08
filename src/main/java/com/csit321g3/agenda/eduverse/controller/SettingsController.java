package com.csit321g3.agenda.eduverse.controller;

import com.csit321g3.agenda.eduverse.dto.PasswordChangeRequest;
import com.csit321g3.agenda.eduverse.dto.PreferencesUpdateRequest;
import com.csit321g3.agenda.eduverse.dto.ProfileUpdateRequest;
import com.csit321g3.agenda.eduverse.dto.SettingsResponse;
import com.csit321g3.agenda.eduverse.service.SettingsService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Account settings for the signed-in user. */
@RestController
@RequestMapping("/api/settings")
public class SettingsController {

    private final SettingsService settingsService;

    public SettingsController(SettingsService settingsService) {
        this.settingsService = settingsService;
    }

    @GetMapping
    public SettingsResponse get(Authentication authentication) {
        return settingsService.get(authentication.getName());
    }

    @PutMapping("/profile")
    public SettingsResponse updateProfile(@RequestBody ProfileUpdateRequest request, Authentication authentication) {
        return settingsService.updateProfile(request, authentication.getName());
    }

    @PutMapping("/preferences")
    public SettingsResponse updatePreferences(
            @RequestBody PreferencesUpdateRequest request,
            Authentication authentication
    ) {
        return settingsService.updatePreferences(request, authentication.getName());
    }

    @PutMapping("/password")
    public ResponseEntity<Void> changePassword(
            @RequestBody PasswordChangeRequest request,
            Authentication authentication
    ) {
        settingsService.changePassword(request, authentication.getName());
        return ResponseEntity.noContent().build();
    }
}
