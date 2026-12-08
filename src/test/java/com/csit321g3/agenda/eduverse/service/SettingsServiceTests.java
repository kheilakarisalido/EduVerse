package com.csit321g3.agenda.eduverse.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.csit321g3.agenda.eduverse.dto.PasswordChangeRequest;
import com.csit321g3.agenda.eduverse.dto.PreferencesUpdateRequest;
import com.csit321g3.agenda.eduverse.dto.ProfileUpdateRequest;
import com.csit321g3.agenda.eduverse.dto.SettingsResponse;
import com.csit321g3.agenda.eduverse.entity.Student;
import com.csit321g3.agenda.eduverse.repository.UserRepository;
import com.csit321g3.agenda.eduverse.repository.UserSettingsRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

class SettingsServiceTests {

    private static final String EMAIL = "student@example.com";

    private final UserRepository userRepository = mock(UserRepository.class);
    private final UserSettingsRepository settingsRepository = mock(UserSettingsRepository.class);
    private final PasswordEncoder encoder = new BCryptPasswordEncoder(4);
    private final SettingsService service = new SettingsService(userRepository, settingsRepository, encoder);

    @Test
    void defaultsSplitTheDisplayNameAndUseTheAccountEmail() {
        Student student = student("Juan Dela Cruz", "secret123");
        when(userRepository.findByEmailIgnoreCase(EMAIL)).thenReturn(Optional.of(student));
        when(settingsRepository.findById(4L)).thenReturn(Optional.empty());

        SettingsResponse response = service.get(EMAIL);

        assertEquals("Juan Dela", response.profile().firstName());
        assertEquals("Cruz", response.profile().lastName());
        assertEquals(EMAIL, response.profile().email());
        assertEquals(true, response.notifications().enabled());
    }

    @Test
    void updatingProfileAlsoUpdatesTheStudentsDisplayName() {
        Student student = student("Old Name", "secret123");
        when(userRepository.findByEmailIgnoreCase(EMAIL)).thenReturn(Optional.of(student));
        when(settingsRepository.findById(4L)).thenReturn(Optional.empty());

        service.updateProfile(new ProfileUpdateRequest(" Ana ", "Reyes", "9221234567", "Female", null, null, null), EMAIL);

        assertEquals("Ana Reyes", student.getDisplayName());
        verify(settingsRepository).save(any());
    }

    @Test
    void profileRejectsNonImageAvatar() {
        when(userRepository.findByEmailIgnoreCase(EMAIL)).thenReturn(Optional.of(student("A B", "secret123")));
        ProfileUpdateRequest request = new ProfileUpdateRequest("A", "B", null, null, null, null, "javascript:alert(1)");

        assertEquals(HttpStatus.BAD_REQUEST,
                assertThrows(ResponseStatusException.class, () -> service.updateProfile(request, EMAIL)).getStatusCode());
    }

    @Test
    void preferencesRejectBadTimes() {
        when(userRepository.findByEmailIgnoreCase(EMAIL)).thenReturn(Optional.of(student("A B", "secret123")));
        PreferencesUpdateRequest request = new PreferencesUpdateRequest(null, null, true, "25:00", null);

        assertThrows(ResponseStatusException.class, () -> service.updatePreferences(request, EMAIL));
    }

    @Test
    void changePasswordRequiresTheCurrentPassword() {
        Student student = student("A B", "secret123");
        when(userRepository.findByEmailIgnoreCase(EMAIL)).thenReturn(Optional.of(student));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.changePassword(new PasswordChangeRequest("wrong-pass", "newpassword1"), EMAIL));

        assertEquals("Current password is incorrect.", ex.getReason());
        verify(userRepository, never()).save(any());
    }

    @Test
    void changePasswordStoresANewHash() {
        Student student = student("A B", "secret123");
        when(userRepository.findByEmailIgnoreCase(EMAIL)).thenReturn(Optional.of(student));

        service.changePassword(new PasswordChangeRequest("secret123", "newpassword1"), EMAIL);

        assertEquals(true, encoder.matches("newpassword1", student.getPassword()));
        verify(userRepository).save(student);
    }

    private Student student(String displayName, String rawPassword) {
        Student student = new Student();
        student.setUserid(4L);
        student.setEmail(EMAIL);
        student.setDisplayName(displayName);
        student.setPassword(encoder.encode(rawPassword));
        return student;
    }
}
