package com.csit321g3.agenda.eduverse.service;

import com.csit321g3.agenda.eduverse.entity.AchievementCriteria;
import com.csit321g3.agenda.eduverse.entity.Student;
import com.csit321g3.agenda.eduverse.repository.FocusSessionRepository;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/** Measures how far a student is towards an achievement's criteria. */
@Service
public class AchievementProgressService {

    private final EntityManager entityManager;
    private final FocusSessionRepository focusSessionRepository;

    public AchievementProgressService(EntityManager entityManager, FocusSessionRepository focusSessionRepository) {
        this.entityManager = entityManager;
        this.focusSessionRepository = focusSessionRepository;
    }

    /**
     * Runs in its own transaction: in PostgreSQL a failed query aborts the whole
     * transaction, so a broken count here must not break the caller's queries.
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true)
    public long progressFor(AchievementCriteria criteria, Student student) {
        Long id = student.getUserid();
        return switch (criteria) {
            case NONE -> 0L;
            case QUESTS_CREATED -> count("select count(q) from Quest q where q.student.userid = :id", id);
            case MILESTONES_COMPLETED -> count(
                    "select count(m) from Milestone m where m.student.userid = :id and m.completed = true", id);
            case STUDY_GROUPS_JOINED -> count(
                    "select count(m) from StudyGroupMember m where m.user.userid = :id", id);
            case FOCUS_SESSIONS -> focusSessionRepository.countByStudent_Userid(id);
            case STREAK_DAYS -> student.getDailyStreakCount() != null ? student.getDailyStreakCount() : 0;
            case LEVEL_REACHED -> student.getLevel();
        };
    }

    private long count(String jpql, Long studentId) {
        return entityManager.createQuery(jpql, Long.class).setParameter("id", studentId).getSingleResult();
    }
}
