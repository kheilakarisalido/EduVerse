package com.csit321g3.agenda.eduverse.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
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

    @Test
    void completingQuestAwardsTenExperienceAndUpdatesLevel() {
        Student student = student(4L);
        student.setExperience(90L);
        when(studentRepository.findByEmailIgnoreCase("student@example.com"))
                .thenReturn(Optional.of(student));

        Quest quest = quest(student, "Active", false);
        when(questRepository.findByQuestIdAndStudent_Userid(12L, 4L))
                .thenReturn(Optional.of(quest));
        when(questRepository.save(any(Quest.class))).thenAnswer(invocation -> invocation.getArgument(0));

        QuestRequest request = new QuestRequest();
        request.setName("Read chapter");
        request.setStatus("Completed");

        QuestResponse response = questService.update(12L, request, "student@example.com");

        assertEquals(100L, student.getExperience());
        assertEquals(2, student.getLevel());
        assertEquals("Completed", response.getStatus());
        assertTrue(response.isXpAwarded());
        assertTrue(quest.isXpAwarded());
        verify(studentRepository).save(student);
    }

    @Test
    void completingPreviouslyRewardedQuestDoesNotAwardExperienceAgain() {
        Student student = student(4L);
        student.setExperience(10L);
        when(studentRepository.findByEmailIgnoreCase("student@example.com"))
                .thenReturn(Optional.of(student));

        Quest quest = quest(student, "Active", true);
        when(questRepository.findByQuestIdAndStudent_Userid(12L, 4L))
                .thenReturn(Optional.of(quest));
        when(questRepository.save(any(Quest.class))).thenAnswer(invocation -> invocation.getArgument(0));

        QuestRequest request = new QuestRequest();
        request.setName("Read chapter");
        request.setStatus("Completed");

        questService.update(12L, request, "student@example.com");

        assertEquals(10L, student.getExperience());
        verify(studentRepository, never()).save(student);
    }

    private Student student(Long id) {
        Student student = new Student();
        student.setUserid(id);
        return student;
    }

    private Quest quest(Student student, String status, boolean xpAwarded) {
        Quest quest = new Quest();
        quest.setQuestId(12L);
        quest.setStudent(student);
        quest.setName("Read chapter");
        quest.setStatus(status);
        quest.setXpAwarded(xpAwarded);
        return quest;
    }
}
