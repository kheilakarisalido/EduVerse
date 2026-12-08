package com.csit321g3.agenda.eduverse.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.csit321g3.agenda.eduverse.dto.AchievementRequest;
import com.csit321g3.agenda.eduverse.dto.AchievementResponse;
import com.csit321g3.agenda.eduverse.dto.CollectAchievementResponse;
import com.csit321g3.agenda.eduverse.entity.Achievement;
import com.csit321g3.agenda.eduverse.entity.AchievementCriteria;
import com.csit321g3.agenda.eduverse.entity.Student;
import com.csit321g3.agenda.eduverse.entity.StudentAchievement;
import com.csit321g3.agenda.eduverse.repository.AchievementRepository;
import com.csit321g3.agenda.eduverse.repository.StudentAchievementRepository;
import com.csit321g3.agenda.eduverse.repository.StudentRepository;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

class AchievementServiceTests {

    private static final String EMAIL = "student@example.com";

    private final AchievementRepository achievementRepository = mock(AchievementRepository.class);
    private final StudentAchievementRepository studentAchievementRepository = mock(StudentAchievementRepository.class);
    private final StudentRepository studentRepository = mock(StudentRepository.class);
    private final AchievementProgressService progressService = mock(AchievementProgressService.class);
    private final AchievementService service = new AchievementService(
            achievementRepository, studentAchievementRepository, studentRepository, progressService);

    @Test
    void getAllGivesEachAchievementTheStudentsStatus() {
        Student student = student();
        Achievement earned = achievement(1L, AchievementCriteria.QUESTS_CREATED, 1, 100);
        Achievement collectable = achievement(2L, AchievementCriteria.FOCUS_SESSIONS, 4, 150);
        Achievement locked = achievement(3L, AchievementCriteria.STREAK_DAYS, 7, 200);
        when(studentRepository.findByEmailIgnoreCase(EMAIL)).thenReturn(Optional.of(student));
        when(achievementRepository.findAllByOrderByAchievementIdAsc()).thenReturn(List.of(earned, collectable, locked));
        when(studentAchievementRepository.findAllByStudent_Userid(4L)).thenReturn(List.of(collected(student, earned)));
        when(progressService.progressFor(AchievementCriteria.QUESTS_CREATED, student)).thenReturn(3L);
        when(progressService.progressFor(AchievementCriteria.FOCUS_SESSIONS, student)).thenReturn(4L);
        when(progressService.progressFor(AchievementCriteria.STREAK_DAYS, student)).thenReturn(2L);

        List<AchievementResponse> result = service.getAll(EMAIL);

        assertEquals("earned", result.get(0).status());
        assertEquals("collectable", result.get(1).status());
        assertEquals("locked", result.get(2).status());
        assertEquals(2L, result.get(2).progress());
    }

    @Test
    void adminsSeeAchievementsWithoutAStatus() {
        when(studentRepository.findByEmailIgnoreCase("admin@example.com")).thenReturn(Optional.empty());
        when(achievementRepository.findAllByOrderByAchievementIdAsc())
                .thenReturn(List.of(achievement(1L, AchievementCriteria.NONE, 0, 50)));

        assertNull(service.getAll("admin@example.com").getFirst().status());
    }

    @Test
    void promotedStudentAdminsSeeNoStatusAndNoProgressIsMeasured() {
        Student admin = student();
        admin.setRole("ADMINISTRATOR");
        when(studentRepository.findByEmailIgnoreCase(EMAIL)).thenReturn(Optional.of(admin));
        when(achievementRepository.findAllByOrderByAchievementIdAsc())
                .thenReturn(List.of(achievement(1L, AchievementCriteria.QUESTS_CREATED, 1, 50)));

        assertNull(service.getAll(EMAIL).getFirst().status());
        verify(progressService, never()).progressFor(any(), any());
    }

    @Test
    void aBrokenProgressQueryShowsThatAchievementAsLockedInsteadOfFailingThePage() {
        Student student = student();
        when(studentRepository.findByEmailIgnoreCase(EMAIL)).thenReturn(Optional.of(student));
        when(achievementRepository.findAllByOrderByAchievementIdAsc()).thenReturn(List.of(
                achievement(1L, AchievementCriteria.QUESTS_CREATED, 1, 100),
                achievement(2L, AchievementCriteria.NONE, 0, 50)));
        when(progressService.progressFor(AchievementCriteria.QUESTS_CREATED, student))
                .thenThrow(new RuntimeException("operator does not exist: character varying = bigint"));

        List<AchievementResponse> result = service.getAll(EMAIL);

        assertEquals("locked", result.get(0).status());
        assertEquals("collectable", result.get(1).status());
    }

    @Test
    void collectAwardsXpCoinsAndLevelsUp() {
        Student student = student();
        student.setExperience(950L);
        student.setLevel(1);
        student.setCoinBalance(10.0);
        Achievement achievement = achievement(2L, AchievementCriteria.FOCUS_SESSIONS, 4, 150);
        achievement.setRewardCoins(5.0);
        when(studentRepository.findByEmailIgnoreCase(EMAIL)).thenReturn(Optional.of(student));
        when(achievementRepository.findById(2L)).thenReturn(Optional.of(achievement));
        when(progressService.progressFor(AchievementCriteria.FOCUS_SESSIONS, student)).thenReturn(4L);
        when(studentAchievementRepository.saveAndFlush(any())).thenAnswer(inv -> inv.getArgument(0));

        CollectAchievementResponse response = service.collect(2L, EMAIL);

        assertEquals("earned", response.achievement().status());
        assertEquals(1100L, response.experience());
        assertEquals(5, response.level());
        assertEquals(15.0, response.coinBalance());
        verify(studentRepository).save(student);
    }

    @Test
    void collectRejectsLockedAchievement() {
        Student student = student();
        Achievement achievement = achievement(3L, AchievementCriteria.STREAK_DAYS, 7, 200);
        when(studentRepository.findByEmailIgnoreCase(EMAIL)).thenReturn(Optional.of(student));
        when(achievementRepository.findById(3L)).thenReturn(Optional.of(achievement));
        when(progressService.progressFor(AchievementCriteria.STREAK_DAYS, student)).thenReturn(6L);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.collect(3L, EMAIL));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        verify(studentAchievementRepository, never()).saveAndFlush(any());
    }

    @Test
    void collectRejectsSecondCollection() {
        Student student = student();
        when(studentRepository.findByEmailIgnoreCase(EMAIL)).thenReturn(Optional.of(student));
        when(achievementRepository.findById(1L))
                .thenReturn(Optional.of(achievement(1L, AchievementCriteria.NONE, 0, 50)));
        when(studentAchievementRepository.existsByStudent_UseridAndAchievement_AchievementId(4L, 1L)).thenReturn(true);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.collect(1L, EMAIL));

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
    }

    @Test
    void createRejectsUnknownCriteriaAndUnsafeIcons() {
        AchievementRequest badCriteria = new AchievementRequest("A", null, null, 10, null, "HACKING", 1);
        AchievementRequest badIcon = new AchievementRequest("A", null, "javascript:alert(1)", 10, null, null, null);

        assertEquals(HttpStatus.BAD_REQUEST,
                assertThrows(ResponseStatusException.class, () -> service.create(badCriteria)).getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST,
                assertThrows(ResponseStatusException.class, () -> service.create(badIcon)).getStatusCode());
    }

    @Test
    void deleteRemovesCollectedRecordsFirst() {
        Achievement achievement = achievement(5L, AchievementCriteria.NONE, 0, 10);
        when(achievementRepository.findById(5L)).thenReturn(Optional.of(achievement));

        service.delete(5L);

        verify(studentAchievementRepository).deleteAllForAchievement(5L);
        verify(achievementRepository).delete(achievement);
    }

    private Student student() {
        Student student = new Student();
        student.setUserid(4L);
        student.setEmail(EMAIL);
        return student;
    }

    private Achievement achievement(Long id, AchievementCriteria criteria, int threshold, int xp) {
        Achievement a = new Achievement();
        a.setAchievementId(id);
        a.setAchievementName("Achievement " + id);
        a.setCriteriaType(criteria.name());
        a.setCriteriaThreshold(threshold);
        a.setXpReward(xp);
        return a;
    }

    private StudentAchievement collected(Student student, Achievement achievement) {
        StudentAchievement sa = new StudentAchievement();
        sa.setStudent(student);
        sa.setAchievement(achievement);
        sa.setCollectedAt(Instant.parse("2026-11-29T10:00:00Z"));
        return sa;
    }
}
