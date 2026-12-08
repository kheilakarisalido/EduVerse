package com.csit321g3.agenda.eduverse.service;

import com.csit321g3.agenda.eduverse.dto.FocusGoalRequest;
import com.csit321g3.agenda.eduverse.dto.FocusGoalResponse;
import com.csit321g3.agenda.eduverse.entity.FocusGoal;
import com.csit321g3.agenda.eduverse.entity.Student;
import com.csit321g3.agenda.eduverse.repository.FocusGoalRepository;
import com.csit321g3.agenda.eduverse.repository.StudentRepository;
import java.time.Instant;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class FocusGoalService {

    static final int MAX_TEXT_LENGTH = 200;
    static final int MAX_GOALS = 50;

    private final FocusGoalRepository focusGoalRepository;
    private final StudentRepository studentRepository;

    public FocusGoalService(FocusGoalRepository focusGoalRepository, StudentRepository studentRepository) {
        this.focusGoalRepository = focusGoalRepository;
        this.studentRepository = studentRepository;
    }

    @Transactional(readOnly = true)
    public List<FocusGoalResponse> getAll(String email) {
        Student student = getStudent(email);
        return focusGoalRepository.findAllByStudent_UseridOrderByCreatedAtAscGoalIdAsc(student.getUserid())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public FocusGoalResponse create(FocusGoalRequest request, String email) {
        String text = requireText(request != null ? request.text() : null);
        Student student = getStudent(email);
        if (focusGoalRepository.countByStudent_Userid(student.getUserid()) >= MAX_GOALS) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "You can have at most " + MAX_GOALS + " goals. Remove some first.");
        }

        FocusGoal goal = new FocusGoal();
        goal.setStudent(student);
        goal.setText(text);
        goal.setDone(false);
        goal.setCreatedAt(Instant.now());
        return toResponse(focusGoalRepository.save(goal));
    }

    @Transactional
    public FocusGoalResponse update(Long id, FocusGoalRequest request, String email) {
        if (request == null || (request.text() == null && request.done() == null)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nothing to update.");
        }
        FocusGoal goal = getGoal(id, getStudent(email));
        if (request.text() != null) {
            goal.setText(requireText(request.text()));
        }
        if (request.done() != null) {
            goal.setDone(request.done());
        }
        return toResponse(focusGoalRepository.save(goal));
    }

    @Transactional
    public void delete(Long id, String email) {
        focusGoalRepository.delete(getGoal(id, getStudent(email)));
    }

    private Student getStudent(String email) {
        return studentRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN,
                        "Only students can keep focus goals."));
    }

    private FocusGoal getGoal(Long id, Student student) {
        return focusGoalRepository.findByGoalIdAndStudent_Userid(id, student.getUserid())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Goal " + id + " not found."));
    }

    private String requireText(String text) {
        if (text == null || text.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Goal text is required.");
        }
        String trimmed = text.trim();
        if (trimmed.length() > MAX_TEXT_LENGTH) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Goal must be at most " + MAX_TEXT_LENGTH + " characters.");
        }
        return trimmed;
    }

    private FocusGoalResponse toResponse(FocusGoal goal) {
        return new FocusGoalResponse(goal.getGoalId(), goal.getText(), goal.isDone(), goal.getCreatedAt().toString());
    }
}
