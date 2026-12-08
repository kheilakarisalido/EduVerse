package com.csit321g3.agenda.eduverse.controller;

import com.csit321g3.agenda.eduverse.dto.FocusSessionRequest;
import com.csit321g3.agenda.eduverse.service.FocusSessionService;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/focus-sessions")
public class FocusSessionController {

    private final FocusSessionService focusSessionService;

    public FocusSessionController(FocusSessionService focusSessionService) {
        this.focusSessionService = focusSessionService;
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> record(
            @RequestBody FocusSessionRequest request,
            Authentication authentication
    ) {
        Integer minutes = request != null ? request.durationMinutes() : null;
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(focusSessionService.record(minutes, authentication.getName()));
    }
}
