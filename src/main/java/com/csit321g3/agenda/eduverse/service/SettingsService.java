package com.csit321g3.agenda.eduverse.service;

import com.csit321g3.agenda.eduverse.dto.PasswordChangeRequest;
import com.csit321g3.agenda.eduverse.dto.PreferencesUpdateRequest;
import com.csit321g3.agenda.eduverse.dto.ProfileUpdateRequest;
import com.csit321g3.agenda.eduverse.dto.SettingsResponse;
import com.csit321g3.agenda.eduverse.entity.Student;
import com.csit321g3.agenda.eduverse.entity.User;
import com.csit321g3.agenda.eduverse.entity.UserSettings;
import com.csit321g3.agenda.eduverse.repository.UserRepository;
import com.csit321g3.agenda.eduverse.repository.UserSettingsRepository;
import java.time.Instant;
import java.util.Set;
import java.util.regex.Pattern;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class SettingsService {

    private static final int MIN_PASSWORD_LENGTH = 8;
    /** Roughly a 500 KB image once base64-encoded. */
    private static final int MAX_AVATAR_LENGTH = 700_000;
    private static final Pattern TIME = Pattern.compile("^([01]\\d|2[0-3]):[0-5]\\d$");
    private static final Set<String> GENDERS = Set.of("Male", "Female");

    private final UserRepository userRepository;
    private final UserSettingsRepository settingsRepository;
    private final PasswordEncoder passwordEncoder;

    public SettingsService(
            UserRepository userRepository,
            UserSettingsRepository settingsRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.settingsRepository = settingsRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public SettingsResponse get(String email) {
        User user = getUser(email);
        return toResponse(user, settingsFor(user));
    }

    @Transactional
    public SettingsResponse updateProfile(ProfileUpdateRequest request, String email) {
        if (request == null) {
            throw badRequest("Profile details are required.");
        }
        String firstName = required(request.firstName(), "First name", 80);
        String lastName = required(request.lastName(), "Last name", 80);
        String gender = optional(request.gender(), "Gender", 20);
        if (gender != null && !GENDERS.contains(gender)) {
            throw badRequest("Gender must be Male or Female.");
        }

        User user = getUser(email);
        UserSettings settings = settingsFor(user);
        settings.setFirstName(firstName);
        settings.setLastName(lastName);
        settings.setMobileNumber(optional(request.mobileNumber(), "Mobile number", 32));
        settings.setGender(gender);
        settings.setSchoolId(optional(request.schoolId(), "School ID", 40));
        settings.setAddress(optional(request.address(), "Address", 500));
        settings.setAvatarUrl(validateAvatar(request.avatarUrl()));
        settings.setUpdatedAt(Instant.now());
        settingsRepository.save(settings);

        // Keep the name shown elsewhere (leaderboard, login response) in sync.
        if (user instanceof Student student) {
            student.setDisplayName(firstName + " " + lastName);
            userRepository.save(student);
        }
        return toResponse(user, settings);
    }

    @Transactional
    public SettingsResponse updatePreferences(PreferencesUpdateRequest request, String email) {
        if (request == null) {
            throw badRequest("Preferences are required.");
        }
        User user = getUser(email);
        UserSettings settings = settingsFor(user);

        if (request.loginAlerts() != null) {
            settings.setLoginAlerts(request.loginAlerts());
        }
        if (request.notificationsEnabled() != null) {
            settings.setNotificationsEnabled(request.notificationsEnabled());
        }
        if (request.doNotDisturb() != null) {
            settings.setDoNotDisturb(request.doNotDisturb());
        }
        if (request.dndStart() != null) {
            settings.setDndStart(validateTime(request.dndStart()));
        }
        if (request.dndEnd() != null) {
            settings.setDndEnd(validateTime(request.dndEnd()));
        }
        settings.setUpdatedAt(Instant.now());
        settingsRepository.save(settings);
        return toResponse(user, settings);
    }

    @Transactional
    public void changePassword(PasswordChangeRequest request, String email) {
        if (request == null || isBlank(request.currentPassword()) || isBlank(request.newPassword())) {
            throw badRequest("Current and new password are required.");
        }
        User user = getUser(email);
        if (!passwordEncoder.matches(request.currentPassword(), user.getPassword())) {
            throw badRequest("Current password is incorrect.");
        }
        if (request.newPassword().length() < MIN_PASSWORD_LENGTH) {
            throw badRequest("New password must be at least " + MIN_PASSWORD_LENGTH + " characters.");
        }
        if (request.newPassword().equals(request.currentPassword())) {
            throw badRequest("New password must be different from the current one.");
        }
        user.setPassword(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
    }

    private User getUser(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please sign in again."));
    }

    /** The stored settings, or defaults built from the account if none were saved yet. */
    private UserSettings settingsFor(User user) {
        return settingsRepository.findById(user.getUserid()).orElseGet(() -> {
            UserSettings defaults = new UserSettings();
            defaults.setUserid(user.getUserid());
            if (user instanceof Student student && !isBlank(student.getDisplayName())) {
                String name = student.getDisplayName().trim();
                int space = name.lastIndexOf(' ');
                defaults.setFirstName(space > 0 ? name.substring(0, space) : name);
                defaults.setLastName(space > 0 ? name.substring(space + 1) : "");
            }
            return defaults;
        });
    }

    private SettingsResponse toResponse(User user, UserSettings s) {
        return new SettingsResponse(
                new SettingsResponse.Profile(
                        nullToEmpty(s.getFirstName()),
                        nullToEmpty(s.getLastName()),
                        user.getEmail(),
                        nullToEmpty(s.getMobileNumber()),
                        nullToEmpty(s.getGender()),
                        nullToEmpty(s.getSchoolId()),
                        nullToEmpty(s.getAddress()),
                        nullToEmpty(s.getAvatarUrl())
                ),
                new SettingsResponse.Security(s.isLoginAlerts()),
                new SettingsResponse.Notifications(
                        s.isNotificationsEnabled(),
                        s.isDoNotDisturb(),
                        s.getDndStart(),
                        s.getDndEnd()
                )
        );
    }

    private String validateAvatar(String avatarUrl) {
        if (isBlank(avatarUrl)) {
            return null;
        }
        String trimmed = avatarUrl.trim();
        if (!trimmed.startsWith("data:image/") && !trimmed.startsWith("https://")) {
            throw badRequest("Avatar must be an uploaded image.");
        }
        if (trimmed.length() > MAX_AVATAR_LENGTH) {
            throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE, "Avatar image is too large (max ~500 KB).");
        }
        return trimmed;
    }

    private String validateTime(String value) {
        if (!TIME.matcher(value).matches()) {
            throw badRequest("Times must be in HH:mm format.");
        }
        return value;
    }

    private String required(String value, String field, int maxLength) {
        String result = optional(value, field, maxLength);
        if (result == null) {
            throw badRequest(field + " is required.");
        }
        return result;
    }

    private String optional(String value, String field, int maxLength) {
        if (isBlank(value)) {
            return null;
        }
        String trimmed = value.trim();
        if (trimmed.length() > maxLength) {
            throw badRequest(field + " must be at most " + maxLength + " characters.");
        }
        return trimmed;
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    private static ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
