package com.csit321g3.agenda.eduverse.controller;

import com.csit321g3.agenda.eduverse.dto.CreateStudyGroupRequest;
import com.csit321g3.agenda.eduverse.dto.StudyGroupResponse;
import com.csit321g3.agenda.eduverse.entity.Student;
import com.csit321g3.agenda.eduverse.entity.StudyGroup;
import com.csit321g3.agenda.eduverse.entity.StudyGroupMessage;
import com.csit321g3.agenda.eduverse.entity.User;
import com.csit321g3.agenda.eduverse.repository.StudentRepository;
import com.csit321g3.agenda.eduverse.repository.StudyGroupMessageRepository;
import com.csit321g3.agenda.eduverse.repository.StudyGroupRepository;
import com.csit321g3.agenda.eduverse.repository.UserRepository;
import com.csit321g3.agenda.eduverse.service.StudyGroupService;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(path = "/api/study-groups")
public class StudyGroupController {

    private final StudyGroupService sgserv;
    private final StudyGroupRepository studyGroupRepository;
    private final StudyGroupMessageRepository studyGroupMessageRepository;
    private final UserRepository userRepository;
    private final StudentRepository studentRepository;

    public StudyGroupController(
            StudyGroupService sgserv,
            StudyGroupRepository studyGroupRepository,
            StudyGroupMessageRepository studyGroupMessageRepository,
            UserRepository userRepository,
            StudentRepository studentRepository
    ) {
        this.sgserv = sgserv;
        this.studyGroupRepository = studyGroupRepository;
        this.studyGroupMessageRepository = studyGroupMessageRepository;
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
    }

    @GetMapping
    public List<StudyGroupResponse> getAll(Authentication auth) {
        return sgserv.getAllRoomsForUser(auth.getName());
    }

    @PostMapping
    public ResponseEntity<StudyGroupResponse> create(
            @RequestBody CreateStudyGroupRequest request,
            Authentication auth
    ) {
        StudyGroupResponse created = sgserv.createRoom(request, auth.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PostMapping("/{id}/join")
    public StudyGroupResponse join(
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, String> body,
            Authentication auth
    ) {
        String inviteCode = body != null ? body.get("inviteCode") : null;
        return sgserv.joinRoom(id, auth.getName(), inviteCode);
    }

    @PostMapping("/{id}/leave")
    public ResponseEntity<Void> leave(@PathVariable Long id, Authentication auth) {
        sgserv.leaveRoom(id, auth.getName());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/live")
    public StudyGroupResponse toggleLive(
            @PathVariable Long id,
            @RequestBody Map<String, Boolean> body,
            Authentication auth
    ) {
        boolean studyingNow = Boolean.TRUE.equals(body.get("studyingNow"));
        return sgserv.toggleLiveStudy(id, studyingNow, auth.getName());
    }

    @PostMapping("/{id}/invites")
    public ResponseEntity<Map<String, String>> invitePeer(
            @PathVariable Long id,
            @RequestBody Map<String, String> body,
            Authentication auth
    ) {
        sgserv.invitePeer(id, body.get("email"), auth.getName());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message", "Invitation sent."));
    }

    @GetMapping("/by-invite/{code}")
    public StudyGroupResponse getByInviteCode(@PathVariable String code, Authentication auth) {
        return sgserv.getRoomByInviteCode(code, auth.getName());
    }

    @GetMapping("/{id}/messages")
    public List<Map<String, Object>> getMessages(@PathVariable Long id) {
        return studyGroupMessageRepository.findAllByStudyGroup_GroupIdOrderByCreatedAtAsc(id)
                .stream()
                .map(this::toMessageDto)
                .toList();
    }

    @PostMapping("/{id}/messages")
    public ResponseEntity<Map<String, Object>> postMessage(
            @PathVariable Long id,
            @RequestBody Map<String, String> payload,
            Authentication auth
    ) {
        String body = payload.get("body") != null ? payload.get("body").trim() : "";
        if (body.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Message cannot be empty."));
        }

        String heading = payload.get("heading") != null && !payload.get("heading").isBlank()
                ? payload.get("heading").trim()
                : null;

        StudyGroup group = studyGroupRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Study Group ID " + id + " not found."));
        User author = userRepository.findByEmailIgnoreCase(auth.getName())
                .orElseThrow(() -> new NoSuchElementException("User not found."));

        StudyGroupMessage msg = new StudyGroupMessage();
        msg.setStudyGroup(group);
        msg.setAuthor(author);
        msg.setHeading(heading);
        msg.setBody(body);
        msg.setCreatedAt(Instant.now());

        StudyGroupMessage saved = studyGroupMessageRepository.save(msg);
        return ResponseEntity.status(HttpStatus.CREATED).body(toMessageDto(saved));
    }

    private Map<String, Object> toMessageDto(StudyGroupMessage msg) {
        User author = msg.getAuthor();
        Long uid = author != null ? author.getUserid() : null;
        String authorName = "Campus Scholar";
        if (uid != null) {
            authorName = studentRepository.findById(uid)
                    .map(Student::getDisplayName)
                    .filter(n -> n != null && !n.isBlank())
                    .orElse(author.getEmail());
        }

        boolean isHost = msg.getStudyGroup() != null
                && msg.getStudyGroup().getCreatedBy() != null
                && uid != null
                && uid.equals(msg.getStudyGroup().getCreatedBy().getUserid());

        Map<String, Object> dto = new LinkedHashMap<>();
        dto.put("id", msg.getMessageId());
        dto.put("author", authorName);
        dto.put("role", isHost ? "Group host" : null);
        dto.put("time", msg.getCreatedAt() != null ? msg.getCreatedAt().toString() : "Just now");
        dto.put("heading", msg.getHeading());
        dto.put("body", msg.getBody());
        return dto;
    }
}