package com.csit321g3.agenda.eduverse.controller;

import com.csit321g3.agenda.eduverse.dto.QuestRequest;
import com.csit321g3.agenda.eduverse.dto.QuestResponse;
import com.csit321g3.agenda.eduverse.service.QuestService;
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

@RestController
@RequestMapping("/api/quests")
public class QuestController {

    private final QuestService questService;

    public QuestController(QuestService questService) {
        this.questService = questService;
    }

    @GetMapping
    public List<QuestResponse> getAll(Authentication authentication) {
        return questService.getAll(authentication.getName());
    }

    @GetMapping("/{id}")
    public QuestResponse getById(@PathVariable Long id, Authentication authentication) {
        return questService.getById(id, authentication.getName());
    }

    @PostMapping
    public ResponseEntity<QuestResponse> create(
            @RequestBody QuestRequest request,
            Authentication authentication
    ) {
        QuestResponse created = questService.create(request, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public QuestResponse update(
            @PathVariable Long id,
            @RequestBody QuestRequest request,
            Authentication authentication
    ) {
        return questService.update(id, request, authentication.getName());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, Authentication authentication) {
        questService.delete(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }
}
