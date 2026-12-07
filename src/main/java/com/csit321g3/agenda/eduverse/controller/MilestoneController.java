package com.csit321g3.agenda.eduverse.controller;

import com.csit321g3.agenda.eduverse.dto.MilestoneRequest;
import com.csit321g3.agenda.eduverse.dto.MilestoneResponse;
import com.csit321g3.agenda.eduverse.service.MilestoneService;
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
@RequestMapping("/api/milestones")
public class MilestoneController {

    private final MilestoneService milestoneService;

    public MilestoneController(MilestoneService milestoneService) {
        this.milestoneService = milestoneService;
    }

    @GetMapping
    public List<MilestoneResponse> getAll(Authentication authentication) {
        return milestoneService.getAll(authentication.getName());
    }

    @GetMapping("/{id}")
    public MilestoneResponse getById(@PathVariable Long id, Authentication authentication) {
        return milestoneService.getById(id, authentication.getName());
    }

    @PostMapping
    public ResponseEntity<MilestoneResponse> create(
            @RequestBody MilestoneRequest request,
            Authentication authentication
    ) {
        MilestoneResponse created = milestoneService.create(request, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public MilestoneResponse update(
            @PathVariable Long id,
            @RequestBody MilestoneRequest request,
            Authentication authentication
    ) {
        return milestoneService.update(id, request, authentication.getName());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, Authentication authentication) {
        milestoneService.delete(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }
}
