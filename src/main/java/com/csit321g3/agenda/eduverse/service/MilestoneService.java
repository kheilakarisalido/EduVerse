package com.csit321g3.agenda.eduverse.service;

import com.csit321g3.agenda.eduverse.dto.MilestoneRequest;
import com.csit321g3.agenda.eduverse.dto.MilestoneResponse;
import com.csit321g3.agenda.eduverse.entity.Milestone;
import com.csit321g3.agenda.eduverse.entity.Student;
import com.csit321g3.agenda.eduverse.repository.MilestoneRepository;
import com.csit321g3.agenda.eduverse.repository.StudentRepository;
import com.csit321g3.agenda.eduverse.repository.FocusSessionRepository;
import java.time.Instant;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class MilestoneService {

    private final MilestoneRepository milestoneRepository;
    private final StudentRepository studentRepository;
    private final FocusSessionRepository focusSessionRepository;

    public MilestoneService(
            MilestoneRepository milestoneRepository,
            StudentRepository studentRepository,
            FocusSessionRepository focusSessionRepository
    ) {
        this.milestoneRepository = milestoneRepository;
        this.studentRepository = studentRepository;
        this.focusSessionRepository = focusSessionRepository;
    }

    @Transactional(readOnly = true)
    public List<MilestoneResponse> getAll(String email) {
        Student student = getStudent(email);
        return milestoneRepository.findAllByStudent_UseridOrderByTargetDateAsc(student.getUserid())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public MilestoneResponse getById(Long milestoneId, String email) {
        Student student = getStudent(email);
        return toResponse(getMilestoneForStudent(milestoneId, student.getUserid()));
    }

    @Transactional
    public MilestoneResponse create(MilestoneRequest request, String email) {
        validateRequest(request);
        Student student = getStudent(email);
        boolean completed = Boolean.TRUE.equals(request.getCompleted());

        Milestone milestone = new Milestone();
        milestone.setStudent(student);
        applyRequest(milestone, request);
        milestone.setCompleted(completed);
        milestone.setCompletedAt(completed ? Instant.now() : null);

        return toResponse(milestoneRepository.save(milestone));
    }

    @Transactional
    public MilestoneResponse update(Long milestoneId, MilestoneRequest request, String email) {
        validateRequest(request);
        Student student = getStudent(email);
        Milestone milestone = getMilestoneForStudent(milestoneId, student.getUserid());
        boolean wasCompleted = milestone.isCompleted();
        boolean completed = request.getCompleted() != null
                ? request.getCompleted()
                : wasCompleted;

        applyRequest(milestone, request);
        milestone.setCompleted(completed);
        if (!completed) {
            milestone.setCompletedAt(null);
        } else if (!wasCompleted || milestone.getCompletedAt() == null) {
            milestone.setCompletedAt(Instant.now());
        }

        return toResponse(milestoneRepository.save(milestone));
    }

    @Transactional
    public void delete(Long milestoneId, String email) {
        Student student = getStudent(email);
        milestoneRepository.delete(getMilestoneForStudent(milestoneId, student.getUserid()));
    }

    private Student getStudent(String email) {
        return studentRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Only students can manage milestones."
                ));
    }

    private Milestone getMilestoneForStudent(Long milestoneId, Long studentId) {
        return milestoneRepository.findByMilestoneIdAndStudent_Userid(milestoneId, studentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Milestone " + milestoneId + " not found."
                ));
    }

    private void validateRequest(MilestoneRequest request) {
        if (request == null || request.getTitle() == null || request.getTitle().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Milestone title is required.");
        }
        if (request.getRewardCoins() != null && request.getRewardCoins() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Reward coins cannot be negative.");
        }
        if (request.getNeededSessions() != null && request.getNeededSessions() < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Needed sessions must be at least 1.");
        }
    }

    private void applyRequest(Milestone milestone, MilestoneRequest request) {
        milestone.setTitle(request.getTitle().trim());
        milestone.setDescription(request.getDescription());
        milestone.setTargetDate(request.getTargetDate());
        milestone.setRewardCoins(request.getRewardCoins());
        milestone.setNeededSessions(request.getNeededSessions() != null
                ? request.getNeededSessions()
                : 1);
    }

    private MilestoneResponse toResponse(Milestone milestone) {
        long progressSessions = focusSessionRepository.countByStudent_Userid(
                milestone.getStudent().getUserid()
        );
        return new MilestoneResponse(
                milestone.getMilestoneId(),
                milestone.getStudent().getUserid(),
                milestone.getTitle(),
                milestone.getDescription(),
                milestone.getTargetDate(),
                milestone.isCompleted(),
                milestone.getCompletedAt(),
                milestone.getRewardCoins(),
                milestone.getNeededSessions() != null ? milestone.getNeededSessions() : 1,
                progressSessions
        );
    }
}
