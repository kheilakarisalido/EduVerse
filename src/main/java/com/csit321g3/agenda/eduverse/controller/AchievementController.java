package com.csit321g3.agenda.eduverse.controller;

import com.csit321g3.agenda.eduverse.dto.AchievementRequest;
import com.csit321g3.agenda.eduverse.dto.AchievementResponse;
import com.csit321g3.agenda.eduverse.dto.CollectAchievementResponse;
import com.csit321g3.agenda.eduverse.service.AchievementService;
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

/**
 * Reading and collecting is open to any signed-in user; create/update/delete
 * are restricted to ADMINISTRATOR in SecurityConfig.
 */
@RestController
@RequestMapping("/api/achievements")
public class AchievementController {

    private final AchievementService achievementService;

    public AchievementController(AchievementService achievementService) {
        this.achievementService = achievementService;
    }

    @GetMapping
    public List<AchievementResponse> getAll(Authentication authentication) {
        return achievementService.getAll(authentication.getName());
    }

    @GetMapping("/{id}")
    public AchievementResponse getById(@PathVariable Long id, Authentication authentication) {
        return achievementService.getById(id, authentication.getName());
    }

    @PostMapping("/{id}/collect")
    public CollectAchievementResponse collect(@PathVariable Long id, Authentication authentication) {
        return achievementService.collect(id, authentication.getName());
    }

    @PostMapping
    public ResponseEntity<AchievementResponse> create(@RequestBody AchievementRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(achievementService.create(request));
    }

    @PutMapping("/{id}")
    public AchievementResponse update(@PathVariable Long id, @RequestBody AchievementRequest request) {
        return achievementService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        achievementService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
