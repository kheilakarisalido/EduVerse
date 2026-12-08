package com.csit321g3.agenda.eduverse.service;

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
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AchievementService {

    private static final Logger log = LoggerFactory.getLogger(AchievementService.class);

    /** Must match XP_PER_LEVEL in the frontend's utils/progression.js. */
    public static final long XP_PER_LEVEL = 1000L;
    /** Roughly a 500 KB image once base64-encoded. */
    private static final int MAX_ICON_LENGTH = 700_000;

    private final AchievementRepository achievementRepository;
    private final StudentAchievementRepository studentAchievementRepository;
    private final StudentRepository studentRepository;
    private final AchievementProgressService progressService;

    public AchievementService(
            AchievementRepository achievementRepository,
            StudentAchievementRepository studentAchievementRepository,
            StudentRepository studentRepository,
            AchievementProgressService progressService
    ) {
        this.achievementRepository = achievementRepository;
        this.studentAchievementRepository = studentAchievementRepository;
        this.studentRepository = studentRepository;
        this.progressService = progressService;
    }

    /** All achievements; for students each one carries their own status and progress. */
    @Transactional(readOnly = true)
    public List<AchievementResponse> getAll(String email) {
        List<Achievement> achievements = achievementRepository.findAllByOrderByAchievementIdAsc();
        Optional<Student> student = studentRepository.findByEmailIgnoreCase(email);
        // Admins manage achievements rather than earn them, so they get no status.
        if (student.isEmpty() || AdminService.ADMIN_ROLE.equalsIgnoreCase(student.get().getRole())) {
            return achievements.stream().map(a -> toResponse(a, null, 0L, null)).toList();
        }

        Map<Long, StudentAchievement> collected = collectedBy(student.get());
        Map<AchievementCriteria, Long> progressCache = new EnumMap<>(AchievementCriteria.class);
        return achievements.stream()
                .map(a -> {
                    AchievementCriteria criteria = criteriaOf(a);
                    long progress = progressCache.computeIfAbsent(criteria,
                            c -> progressOrZero(c, student.get()));
                    StudentAchievement earned = collected.get(a.getAchievementId());
                    return toResponse(a, statusFor(a, progress, earned), progress, earned);
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public AchievementResponse getById(Long id, String email) {
        return getAll(email).stream()
                .filter(a -> a.id().equals(id))
                .findFirst()
                .orElseThrow(() -> notFound(id));
    }

    @Transactional
    public AchievementResponse create(AchievementRequest request) {
        Achievement achievement = new Achievement();
        achievement.setCreatedAt(Instant.now());
        apply(achievement, request);
        return toResponse(achievementRepository.save(achievement), null, 0L, null);
    }

    @Transactional
    public AchievementResponse update(Long id, AchievementRequest request) {
        Achievement achievement = achievementRepository.findById(id).orElseThrow(() -> notFound(id));
        apply(achievement, request);
        return toResponse(achievementRepository.save(achievement), null, 0L, null);
    }

    @Transactional
    public void delete(Long id) {
        Achievement achievement = achievementRepository.findById(id).orElseThrow(() -> notFound(id));
        studentAchievementRepository.deleteAllForAchievement(id);
        achievementRepository.delete(achievement);
    }

    /** Marks the achievement as earned and pays out its XP and coins. Each student can collect once. */
    @Transactional
    public CollectAchievementResponse collect(Long id, String email) {
        Student student = studentRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN,
                        "Only students can collect achievements."));
        Achievement achievement = achievementRepository.findById(id).orElseThrow(() -> notFound(id));

        if (studentAchievementRepository.existsByStudent_UseridAndAchievement_AchievementId(student.getUserid(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "You already collected this achievement.");
        }
        long progress;
        try {
            progress = progressService.progressFor(criteriaOf(achievement), student);
        } catch (RuntimeException ex) {
            log.warn("Could not measure {} for achievement {}: {}", criteriaOf(achievement), id, ex.getMessage());
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Progress for this achievement can't be checked right now. Please try again later.");
        }
        if (progress < thresholdOf(achievement)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This achievement is still locked.");
        }

        StudentAchievement earned = new StudentAchievement();
        earned.setStudent(student);
        earned.setAchievement(achievement);
        earned.setCollectedAt(Instant.now());
        try {
            studentAchievementRepository.saveAndFlush(earned);
        } catch (DataIntegrityViolationException ex) {
            // Two collect requests raced; the unique constraint stopped the second one.
            throw new ResponseStatusException(HttpStatus.CONFLICT, "You already collected this achievement.");
        }

        long experience = student.getExperience() + xpOf(achievement);
        student.setExperience(experience);
        student.setLevel(Math.max(student.getLevel(), (int) (experience / XP_PER_LEVEL) + 1));
        double coins = (student.getCoinBalance() != null ? student.getCoinBalance() : 0.0) + coinsOf(achievement);
        student.setCoinBalance(coins);
        studentRepository.save(student);

        return new CollectAchievementResponse(
                toResponse(achievement, "earned", progress, earned),
                experience,
                student.getLevel(),
                coins
        );
    }

    private void apply(Achievement achievement, AchievementRequest request) {
        if (request == null || request.name() == null || request.name().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Achievement name is required.");
        }
        if (request.xp() != null && request.xp() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "XP reward cannot be negative.");
        }
        if (request.rewardCoins() != null && request.rewardCoins() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Coin reward cannot be negative.");
        }

        AchievementCriteria criteria;
        try {
            criteria = AchievementCriteria.from(request.criteriaType());
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown criteria type: " + request.criteriaType());
        }
        int threshold = request.criteriaThreshold() != null ? request.criteriaThreshold() : 1;
        if (criteria != AchievementCriteria.NONE && threshold < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Criteria threshold must be at least 1.");
        }

        achievement.setAchievementName(request.name().trim());
        achievement.setDescription(request.description() != null ? request.description().trim() : null);
        achievement.setIcon(validateIcon(request.icon()));
        achievement.setXpReward(request.xp() != null ? request.xp() : 0);
        achievement.setRewardCoins(request.rewardCoins() != null ? request.rewardCoins() : 0.0);
        achievement.setCriteriaType(criteria.name());
        achievement.setCriteriaThreshold(criteria == AchievementCriteria.NONE ? 0 : threshold);
    }

    private String validateIcon(String icon) {
        if (icon == null || icon.isBlank()) {
            return null;
        }
        String trimmed = icon.trim();
        boolean allowed = trimmed.startsWith("/")
                || trimmed.startsWith("https://")
                || trimmed.startsWith("http://")
                || trimmed.startsWith("data:image/");
        if (!allowed) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Icon must be an image URL or an uploaded image.");
        }
        if (trimmed.length() > MAX_ICON_LENGTH) {
            throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE, "Icon image is too large (max ~500 KB).");
        }
        return trimmed;
    }

    /** Progress towards a criteria, or 0 (shown as locked) if it cannot be measured. */
    private long progressOrZero(AchievementCriteria criteria, Student student) {
        try {
            return progressService.progressFor(criteria, student);
        } catch (RuntimeException ex) {
            log.warn("Could not measure {} for student {}: {}", criteria, student.getUserid(), ex.getMessage());
            return 0L;
        }
    }

    private Map<Long, StudentAchievement> collectedBy(Student student) {
        return studentAchievementRepository.findAllByStudent_Userid(student.getUserid()).stream()
                .collect(Collectors.toMap(sa -> sa.getAchievement().getAchievementId(), Function.identity()));
    }

    private String statusFor(Achievement achievement, long progress, StudentAchievement earned) {
        if (earned != null) {
            return "earned";
        }
        return progress >= thresholdOf(achievement) ? "collectable" : "locked";
    }

    private AchievementCriteria criteriaOf(Achievement achievement) {
        try {
            return AchievementCriteria.from(achievement.getCriteriaType());
        } catch (IllegalArgumentException ex) {
            return AchievementCriteria.NONE;
        }
    }

    private int thresholdOf(Achievement achievement) {
        if (criteriaOf(achievement) == AchievementCriteria.NONE || achievement.getCriteriaThreshold() == null) {
            return 0;
        }
        return achievement.getCriteriaThreshold();
    }

    private int xpOf(Achievement achievement) {
        return achievement.getXpReward() != null ? achievement.getXpReward() : 0;
    }

    private double coinsOf(Achievement achievement) {
        return achievement.getRewardCoins() != null ? achievement.getRewardCoins() : 0.0;
    }

    private AchievementResponse toResponse(Achievement a, String status, long progress, StudentAchievement earned) {
        return new AchievementResponse(
                a.getAchievementId(),
                a.getAchievementName(),
                a.getDescription(),
                a.getIcon(),
                xpOf(a),
                coinsOf(a),
                criteriaOf(a).name(),
                thresholdOf(a),
                status,
                progress,
                earned != null ? earned.getCollectedAt().toString() : null
        );
    }

    private ResponseStatusException notFound(Long id) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Achievement " + id + " not found.");
    }
}
