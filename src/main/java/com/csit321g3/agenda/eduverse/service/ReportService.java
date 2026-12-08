package com.csit321g3.agenda.eduverse.service;

import com.csit321g3.agenda.eduverse.dto.ReportResponse;
import com.csit321g3.agenda.eduverse.repository.FocusSessionRepository;
import com.csit321g3.agenda.eduverse.repository.StudentAchievementRepository;
import com.csit321g3.agenda.eduverse.repository.StudentRepository;
import com.csit321g3.agenda.eduverse.repository.UserActivityRepository;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** Builds the admin Reports & Analytics page from real data. */
@Service
public class ReportService {

    private static final DateTimeFormatter DAY_LABEL = DateTimeFormatter.ofPattern("MMM d", Locale.ENGLISH);
    private static final DateTimeFormatter MONTH_LABEL = DateTimeFormatter.ofPattern("MMM", Locale.ENGLISH);

    private final StudentRepository studentRepository;
    private final UserActivityRepository userActivityRepository;
    private final FocusSessionRepository focusSessionRepository;
    private final StudentAchievementRepository studentAchievementRepository;
    private final ZoneId zone;

    public ReportService(
            StudentRepository studentRepository,
            UserActivityRepository userActivityRepository,
            FocusSessionRepository focusSessionRepository,
            StudentAchievementRepository studentAchievementRepository,
            @Value("${eduverse.timezone:Asia/Manila}") String timezone
    ) {
        this.studentRepository = studentRepository;
        this.userActivityRepository = userActivityRepository;
        this.focusSessionRepository = focusSessionRepository;
        this.studentAchievementRepository = studentAchievementRepository;
        this.zone = ZoneId.of(timezone);
    }

    @Transactional(readOnly = true)
    public ReportResponse getReport(String period) {
        return buildReport(period == null ? "week" : period.trim().toLowerCase(), LocalDate.now(zone));
    }

    ReportResponse buildReport(String period, LocalDate today) {
        List<Bucket> buckets = switch (period) {
            case "week" -> dailyBuckets(today);
            case "month" -> sixDayBuckets(today);
            case "semester" -> monthlyBuckets(today);
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "period must be week, month or semester.");
        };

        List<String> labels = new ArrayList<>();
        List<Long> active = new ArrayList<>();
        List<Long> sessions = new ArrayList<>();
        for (Bucket bucket : buckets) {
            labels.add(bucket.label());
            active.add(userActivityRepository.countActiveStudents(bucket.from(), bucket.to()));
            sessions.add(countSessions(bucket.from(), bucket.to()));
        }

        LocalDate periodStart = buckets.getFirst().from();
        List<ReportResponse.AchievementStat> achievementStats = studentAchievementRepository
                .countCollectedPerAchievement().stream()
                .map(row -> new ReportResponse.AchievementStat((String) row[0], ((Number) row[1]).longValue()))
                .toList();

        return new ReportResponse(
                period,
                studentRepository.count(),
                userActivityRepository.countActiveStudents(periodStart, today),
                sessions.stream().mapToLong(Long::longValue).sum(),
                studentAchievementRepository.count(),
                labels,
                active,
                sessions,
                achievementStats
        );
    }

    /** Focus sessions completed on days from..to, inclusive, in the report time zone. */
    private long countSessions(LocalDate from, LocalDate to) {
        return focusSessionRepository.countByCompletedAtGreaterThanEqualAndCompletedAtLessThan(
                from.atStartOfDay(zone).toInstant(),
                to.plusDays(1).atStartOfDay(zone).toInstant()
        );
    }

    /** Last 7 days, one bucket per day. */
    private List<Bucket> dailyBuckets(LocalDate today) {
        List<Bucket> buckets = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate day = today.minusDays(i);
            buckets.add(new Bucket(day.format(DAY_LABEL), day, day));
        }
        return buckets;
    }

    /** Last 30 days in five 6-day buckets, labelled by their last day. */
    private List<Bucket> sixDayBuckets(LocalDate today) {
        List<Bucket> buckets = new ArrayList<>();
        for (int i = 4; i >= 0; i--) {
            LocalDate end = today.minusDays(i * 6L);
            buckets.add(new Bucket(end.format(DAY_LABEL), end.minusDays(5), end));
        }
        return buckets;
    }

    /** The current month and the four before it. */
    private List<Bucket> monthlyBuckets(LocalDate today) {
        List<Bucket> buckets = new ArrayList<>();
        for (int i = 4; i >= 0; i--) {
            LocalDate start = today.withDayOfMonth(1).minusMonths(i);
            LocalDate end = i == 0 ? today : start.plusMonths(1).minusDays(1);
            buckets.add(new Bucket(start.format(MONTH_LABEL), start, end));
        }
        return buckets;
    }

    private record Bucket(String label, LocalDate from, LocalDate to) {
    }
}
