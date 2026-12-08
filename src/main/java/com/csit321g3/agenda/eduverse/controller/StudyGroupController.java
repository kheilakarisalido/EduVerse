package com.csit321g3.agenda.eduverse.controller;

import com.csit321g3.agenda.eduverse.dto.CreateStudyGroupRequest;
import com.csit321g3.agenda.eduverse.dto.StudyGroupResponse;
import com.csit321g3.agenda.eduverse.service.StudyGroupService;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(path = "/api/study-groups")
public class StudyGroupController {

    private final StudyGroupService sgserv;

    public StudyGroupController(StudyGroupService sgserv) {
        this.sgserv = sgserv;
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
}