package com.csit321g3.agenda.eduverse.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.csit321g3.agenda.eduverse.dto.MilestoneRequest;
import com.csit321g3.agenda.eduverse.dto.MilestoneResponse;
import com.csit321g3.agenda.eduverse.entity.Milestone;
import com.csit321g3.agenda.eduverse.entity.Student;
import com.csit321g3.agenda.eduverse.repository.MilestoneRepository;
import com.csit321g3.agenda.eduverse.repository.FocusSessionRepository;
import com.csit321g3.agenda.eduverse.repository.StudentRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

class MilestoneServiceTests {

    private final MilestoneRepository milestoneRepository = mock(MilestoneRepository.class);
    private final StudentRepository studentRepository = mock(StudentRepository.class);
    private final FocusSessionRepository focusSessionRepository = mock(FocusSessionRepository.class);
    private final MilestoneService milestoneService =
            new MilestoneService(milestoneRepository, studentRepository, focusSessionRepository);

    @Test
    void createAssignsMilestoneToAuthenticatedStudentAndSetsCompletionTime() {
        Student student = student(5L);
        when(studentRepository.findByEmailIgnoreCase("student@example.com"))
                .thenReturn(Optional.of(student));
        when(milestoneRepository.save(any(Milestone.class))).thenAnswer(invocation -> {
            Milestone milestone = invocation.getArgument(0);
            milestone.setMilestoneId(10L);
            return milestone;
        });

        MilestoneRequest request = new MilestoneRequest();
        request.setTitle("Finish a course");
        request.setCompleted(true);

        MilestoneResponse response = milestoneService.create(request, "student@example.com");

        assertEquals(10L, response.getMilestoneId());
        assertEquals(5L, response.getStudentId());
        assertEquals("Finish a course", response.getTitle());
        assertNotNull(response.getCompletedAt());
    }

    @Test
    void getByIdReturnsNotFoundWhenMilestoneIsNotOwnedByAuthenticatedStudent() {
        Student student = student(5L);
        when(studentRepository.findByEmailIgnoreCase("student@example.com"))
                .thenReturn(Optional.of(student));
        when(milestoneRepository.findByMilestoneIdAndStudent_Userid(10L, 5L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> milestoneService.getById(10L, "student@example.com")
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verify(milestoneRepository).findByMilestoneIdAndStudent_Userid(10L, 5L);
    }

    private Student student(Long id) {
        Student student = new Student();
        student.setUserid(id);
        return student;
    }
}
