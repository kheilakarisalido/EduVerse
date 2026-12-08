package com.csit321g3.agenda.eduverse.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.csit321g3.agenda.eduverse.dto.QuestRequest;
import com.csit321g3.agenda.eduverse.dto.QuestResponse;
import com.csit321g3.agenda.eduverse.entity.Quest;
import com.csit321g3.agenda.eduverse.entity.Student;
import com.csit321g3.agenda.eduverse.repository.QuestRepository;
import com.csit321g3.agenda.eduverse.repository.StudentRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

class QuestServiceTests {

    private final QuestRepository questRepository = mock(QuestRepository.class);
    private final StudentRepository studentRepository = mock(StudentRepository.class);
    private final QuestService questService = new QuestService(questRepository, studentRepository);

    @Test
    void createAssignsQuestToAuthenticatedStudent() {
        Student student = student(4L);
        when(studentRepository.findByEmailIgnoreCase("student@example.com"))
                .thenReturn(Optional.of(student));
        when(questRepository.save(any(Quest.class))).thenAnswer(invocation -> {
            Quest quest = invocation.getArgument(0);
            quest.setQuestId(12L);
            return quest;
        });

        QuestRequest request = new QuestRequest();
        request.setName("Read chapter");
        request.setDescription("Read chapter 3");
        request.setSubject("Biology");
        request.setChapter("Chapter 3");
        request.setPriority("High");
        request.setDue("Tomorrow");
        request.setStatus("Active");

        QuestResponse response = questService.create(request, "student@example.com");

        assertEquals(12L, response.getQuestId());
        assertEquals(4L, response.getStudentId());
        assertEquals("Read chapter", response.getName());
        assertEquals("Biology", response.getSubject());
        assertEquals("Chapter 3", response.getChapter());
        assertEquals("High", response.getPriority());
        assertEquals("Tomorrow", response.getDue());
        assertEquals("Active", response.getStatus());
    }

    @Test
    void getByIdReturnsNotFoundWhenQuestIsNotOwnedByAuthenticatedStudent() {
        Student student = student(4L);
        when(studentRepository.findByEmailIgnoreCase("student@example.com"))
                .thenReturn(Optional.of(student));
        when(questRepository.findByQuestIdAndStudent_Userid(12L, 4L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> questService.getById(12L, "student@example.com")
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verify(questRepository).findByQuestIdAndStudent_Userid(12L, 4L);
    }

    private Student student(Long id) {
        Student student = new Student();
        student.setUserid(id);
        return student;
    }
}
