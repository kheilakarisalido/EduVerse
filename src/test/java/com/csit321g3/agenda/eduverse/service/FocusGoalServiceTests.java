package com.csit321g3.agenda.eduverse.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.csit321g3.agenda.eduverse.dto.FocusGoalRequest;
import com.csit321g3.agenda.eduverse.dto.FocusGoalResponse;
import com.csit321g3.agenda.eduverse.entity.FocusGoal;
import com.csit321g3.agenda.eduverse.entity.Student;
import com.csit321g3.agenda.eduverse.repository.FocusGoalRepository;
import com.csit321g3.agenda.eduverse.repository.StudentRepository;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

class FocusGoalServiceTests {

    private static final String EMAIL = "student@example.com";

    private final FocusGoalRepository goalRepository = mock(FocusGoalRepository.class);
    private final StudentRepository studentRepository = mock(StudentRepository.class);
    private final FocusGoalService service = new FocusGoalService(goalRepository, studentRepository);

    @Test
    void createSavesTrimmedGoalForTheSignedInStudent() {
        when(studentRepository.findByEmailIgnoreCase(EMAIL)).thenReturn(Optional.of(student()));
        when(goalRepository.save(any(FocusGoal.class))).thenAnswer(inv -> {
            FocusGoal goal = inv.getArgument(0);
            goal.setGoalId(7L);
            return goal;
        });

        FocusGoalResponse response = service.create(new FocusGoalRequest("  Read chapter 3 ", null), EMAIL);

        assertEquals(7L, response.id());
        assertEquals("Read chapter 3", response.text());
        assertEquals(false, response.done());
    }

    @Test
    void getAllReturnsTheStudentsSavedGoals() {
        when(studentRepository.findByEmailIgnoreCase(EMAIL)).thenReturn(Optional.of(student()));
        when(goalRepository.findAllByStudent_UseridOrderByCreatedAtAscGoalIdAsc(4L))
                .thenReturn(List.of(goal(1L, "Outline essay", true)));

        List<FocusGoalResponse> goals = service.getAll(EMAIL);

        assertEquals(1, goals.size());
        assertEquals(true, goals.getFirst().done());
    }

    @Test
    void updateMarksGoalDone() {
        FocusGoal goal = goal(1L, "Outline essay", false);
        when(studentRepository.findByEmailIgnoreCase(EMAIL)).thenReturn(Optional.of(student()));
        when(goalRepository.findByGoalIdAndStudent_Userid(1L, 4L)).thenReturn(Optional.of(goal));
        when(goalRepository.save(goal)).thenReturn(goal);

        assertEquals(true, service.update(1L, new FocusGoalRequest(null, true), EMAIL).done());
    }

    @Test
    void cannotDeleteAnotherStudentsGoal() {
        when(studentRepository.findByEmailIgnoreCase(EMAIL)).thenReturn(Optional.of(student()));
        when(goalRepository.findByGoalIdAndStudent_Userid(99L, 4L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.delete(99L, EMAIL));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        verify(goalRepository, never()).delete(any());
    }

    @Test
    void rejectsBlankAndTooLongGoals() {
        String tooLong = "x".repeat(FocusGoalService.MAX_TEXT_LENGTH + 1);

        assertThrows(ResponseStatusException.class, () -> service.create(new FocusGoalRequest("  ", null), EMAIL));
        assertThrows(ResponseStatusException.class, () -> service.create(new FocusGoalRequest(tooLong, null), EMAIL));
    }

    private Student student() {
        Student student = new Student();
        student.setUserid(4L);
        student.setEmail(EMAIL);
        return student;
    }

    private FocusGoal goal(Long id, String text, boolean done) {
        FocusGoal goal = new FocusGoal();
        goal.setGoalId(id);
        goal.setStudent(student());
        goal.setText(text);
        goal.setDone(done);
        goal.setCreatedAt(Instant.parse("2026-12-09T01:00:00Z"));
        return goal;
    }
}
