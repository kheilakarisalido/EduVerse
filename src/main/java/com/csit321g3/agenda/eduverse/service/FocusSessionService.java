package com.csit321g3.agenda.eduverse.service;

import com.csit321g3.agenda.eduverse.entity.FocusSession;
import com.csit321g3.agenda.eduverse.entity.Student;
import com.csit321g3.agenda.eduverse.entity.Milestone;
import com.csit321g3.agenda.eduverse.repository.FocusSessionRepository;
import com.csit321g3.agenda.eduverse.repository.StudentRepository;
import com.csit321g3.agenda.eduverse.repository.MilestoneRepository;
import java.time.Instant;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class FocusSessionService {

    private static final int MAX_MINUTES = 180;

    private final FocusSessionRepository focusSessionRepository;
    private final StudentRepository studentRepository;
    private final MilestoneRepository milestoneRepository;

    public FocusSessionService(
            FocusSessionRepository focusSessionRepository,
            StudentRepository studentRepository,
            MilestoneRepository milestoneRepository
    ) {
        this.focusSessionRepository = focusSessionRepository;
        this.studentRepository = studentRepository;
        this.milestoneRepository = milestoneRepository;
    }

    /** Records one finished Pomodoro focus block for the signed-in student. */
    @Transactional
    public Map<String, Object> record(Integer durationMinutes, String email) {
        if (durationMinutes == null || durationMinutes < 1 || durationMinutes > MAX_MINUTES) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "durationMinutes must be between 1 and " + MAX_MINUTES + ".");
        }
        Student student = studentRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN,
                        "Only students can record focus sessions."));

        FocusSession session = new FocusSession();
        session.setStudent(student);
        session.setDurationMinutes(durationMinutes);
        session.setCompletedAt(Instant.now());
        FocusSession saved = focusSessionRepository.save(session);
        long totalSessions = focusSessionRepository.countByStudent_Userid(student.getUserid());

        int completedMilestones = 0;
        for (Milestone milestone : milestoneRepository.findAllByStudent_UseridOrderByTargetDateAsc(student.getUserid())) {
            if (milestone.isCompleted()) continue;
            int neededSessions = milestone.getNeededSessions() != null
                    ? milestone.getNeededSessions()
                    : 1;
            if (neededSessions <= 0 || totalSessions < neededSessions) continue;

            milestone.setCompleted(true);
            milestone.setCompletedAt(Instant.now());
            milestoneRepository.save(milestone);
            ExperienceProgression.award(student, 100L);
            completedMilestones++;
        }
        if (completedMilestones > 0) {
            studentRepository.save(student);
        }

        return Map.of(
                "focusSessionId", saved.getFocusSessionId(),
                "totalSessions", totalSessions,
                "completedMilestones", completedMilestones,
                "experienceAwarded", completedMilestones * 100L,
                "experience", student.getExperience(),
                "level", student.getLevel()
        );
    }
}
