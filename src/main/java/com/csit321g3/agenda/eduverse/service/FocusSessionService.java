package com.csit321g3.agenda.eduverse.service;

import com.csit321g3.agenda.eduverse.entity.FocusSession;
import com.csit321g3.agenda.eduverse.entity.Student;
import com.csit321g3.agenda.eduverse.repository.FocusSessionRepository;
import com.csit321g3.agenda.eduverse.repository.StudentRepository;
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

    public FocusSessionService(FocusSessionRepository focusSessionRepository, StudentRepository studentRepository) {
        this.focusSessionRepository = focusSessionRepository;
        this.studentRepository = studentRepository;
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

        return Map.of(
                "focusSessionId", saved.getFocusSessionId(),
                "totalSessions", focusSessionRepository.countByStudent_Userid(student.getUserid())
        );
    }
}
