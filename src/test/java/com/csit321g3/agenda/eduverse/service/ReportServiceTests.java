package com.csit321g3.agenda.eduverse.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.csit321g3.agenda.eduverse.dto.ReportResponse;
import com.csit321g3.agenda.eduverse.repository.FocusSessionRepository;
import com.csit321g3.agenda.eduverse.repository.StudentAchievementRepository;
import com.csit321g3.agenda.eduverse.repository.StudentRepository;
import com.csit321g3.agenda.eduverse.repository.UserActivityRepository;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

class ReportServiceTests {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 8);

    private final StudentRepository studentRepository = mock(StudentRepository.class);
    private final UserActivityRepository activityRepository = mock(UserActivityRepository.class);
    private final FocusSessionRepository focusSessionRepository = mock(FocusSessionRepository.class);
    private final StudentAchievementRepository studentAchievementRepository = mock(StudentAchievementRepository.class);
    private final ReportService service = new ReportService(
            studentRepository, activityRepository, focusSessionRepository, studentAchievementRepository, "Asia/Manila");

    @Test
    void weekReportHasOneBucketPerDayEndingToday() {
        when(studentRepository.count()).thenReturn(12L);
        when(focusSessionRepository.countByCompletedAtGreaterThanEqualAndCompletedAtLessThan(any(), any()))
                .thenReturn(2L);
        when(activityRepository.countActiveStudents(TODAY.minusDays(6), TODAY)).thenReturn(9L);
        when(studentAchievementRepository.countCollectedPerAchievement())
                .thenReturn(List.<Object[]>of(new Object[] {"First Chapter", 3L}));

        ReportResponse report = service.buildReport("week", TODAY);

        assertEquals(List.of("Dec 2", "Dec 3", "Dec 4", "Dec 5", "Dec 6", "Dec 7", "Dec 8"), report.labels());
        assertEquals(12L, report.totalStudents());
        assertEquals(9L, report.activeStudents());
        assertEquals(14L, report.focusSessions());
        assertEquals("First Chapter", report.achievementStats().getFirst().name());
    }

    @Test
    void semesterReportCoversTheLastFiveMonths() {
        when(studentAchievementRepository.countCollectedPerAchievement()).thenReturn(List.of());

        ReportResponse report = service.buildReport("semester", TODAY);

        assertEquals(List.of("Aug", "Sep", "Oct", "Nov", "Dec"), report.labels());
    }

    @Test
    void unknownPeriodIsRejected() {
        assertThrows(ResponseStatusException.class, () -> service.buildReport("decade", TODAY));
    }
}
