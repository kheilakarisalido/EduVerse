package com.csit321g3.agenda.eduverse.service;

import com.csit321g3.agenda.eduverse.dto.QuestRequest;
import com.csit321g3.agenda.eduverse.dto.QuestResponse;
import com.csit321g3.agenda.eduverse.entity.Quest;
import com.csit321g3.agenda.eduverse.entity.Student;
import com.csit321g3.agenda.eduverse.repository.QuestRepository;
import com.csit321g3.agenda.eduverse.repository.StudentRepository;
import java.time.Instant;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class QuestService {

    private static final long QUEST_COMPLETION_XP = 10L;

    private final QuestRepository questRepository;
    private final StudentRepository studentRepository;

    public QuestService(QuestRepository questRepository, StudentRepository studentRepository) {
        this.questRepository = questRepository;
        this.studentRepository = studentRepository;
    }

    @Transactional(readOnly = true)
    public List<QuestResponse> getAll(String email) {
        Student student = getStudent(email);
        return questRepository.findAllByStudent_UseridOrderByCreatedAtDesc(student.getUserid())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public QuestResponse getById(Long questId, String email) {
        Student student = getStudent(email);
        return toResponse(getQuestForStudent(questId, student.getUserid()));
    }

    @Transactional
    public QuestResponse create(QuestRequest request, String email) {
        String name = requireName(request);
        Student student = getStudent(email);

        Quest quest = new Quest();
        quest.setStudent(student);
        quest.setCreatedAt(Instant.now());
        quest.setName(name);
        applyDetails(quest, request);

        return toResponse(questRepository.save(quest));
    }

    @Transactional
    public QuestResponse update(Long questId, QuestRequest request, String email) {
        String name = requireName(request);
        Student student = getStudent(email);
        Quest quest = getQuestForStudent(questId, student.getUserid());
        boolean wasCompleted = isCompleted(quest.getStatus());

        quest.setName(name);
        applyDetails(quest, request);
        if (!wasCompleted && isCompleted(quest.getStatus()) && !quest.isXpAwarded()) {
            ExperienceProgression.award(student, QUEST_COMPLETION_XP);
            studentRepository.save(student);
            quest.setXpAwarded(true);
        }

        return toResponse(questRepository.save(quest));
    }

    @Transactional
    public void delete(Long questId, String email) {
        Student student = getStudent(email);
        questRepository.delete(getQuestForStudent(questId, student.getUserid()));
    }

    private Student getStudent(String email) {
        return studentRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Only students can manage quests."
                ));
    }

    private Quest getQuestForStudent(Long questId, Long studentId) {
        return questRepository.findByQuestIdAndStudent_Userid(questId, studentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Quest " + questId + " not found."
                ));
    }

    private String requireName(QuestRequest request) {
        if (request == null || request.getName() == null || request.getName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quest name is required.");
        }
        return request.getName().trim();
    }

    private void applyDetails(Quest quest, QuestRequest request) {
        quest.setDescription(request.getDescription());
        quest.setSubject(defaultIfBlank(request.getSubject(), quest.getSubject(), "Biology"));
        quest.setChapter(defaultIfBlank(request.getChapter(), quest.getChapter(), "New chapter"));
        quest.setPriority(defaultIfBlank(request.getPriority(), quest.getPriority(), "Medium"));
        quest.setDue(defaultIfBlank(request.getDue(), quest.getDue(), "No date"));
        quest.setStatus(defaultIfBlank(request.getStatus(), quest.getStatus(), "Active"));
    }

    private String defaultIfBlank(String value, String current, String fallback) {
        return value == null || value.isBlank()
                ? (current == null ? fallback : current)
                : value.trim();
    }

    private boolean isCompleted(String status) {
        return "Completed".equalsIgnoreCase(status);
    }

    private QuestResponse toResponse(Quest quest) {
        return new QuestResponse(
                quest.getQuestId(),
                quest.getCreatedAt(),
                quest.getStudent().getUserid(),
                quest.getName(),
                quest.getDescription(),
                quest.getSubject(),
                quest.getChapter(),
                quest.getPriority(),
                quest.getDue(),
                quest.getStatus(),
                quest.isXpAwarded()
        );
    }
}
