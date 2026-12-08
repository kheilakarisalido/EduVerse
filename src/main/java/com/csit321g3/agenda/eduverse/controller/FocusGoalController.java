package com.csit321g3.agenda.eduverse.controller;

import com.csit321g3.agenda.eduverse.dto.FocusGoalRequest;
import com.csit321g3.agenda.eduverse.dto.FocusGoalResponse;
import com.csit321g3.agenda.eduverse.service.FocusGoalService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** The signed-in student's Focus Mode goal checklist. */
@RestController
@RequestMapping("/api/focus-goals")
public class FocusGoalController {

    private final FocusGoalService focusGoalService;

    public FocusGoalController(FocusGoalService focusGoalService) {
        this.focusGoalService = focusGoalService;
    }

    @GetMapping
    public List<FocusGoalResponse> getAll(Authentication authentication) {
        return focusGoalService.getAll(authentication.getName());
    }

    @PostMapping
    public ResponseEntity<FocusGoalResponse> create(
            @RequestBody FocusGoalRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(focusGoalService.create(request, authentication.getName()));
    }

    @PutMapping("/{id}")
    public FocusGoalResponse update(
            @PathVariable Long id,
            @RequestBody FocusGoalRequest request,
            Authentication authentication
    ) {
        return focusGoalService.update(id, request, authentication.getName());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, Authentication authentication) {
        focusGoalService.delete(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }
}
