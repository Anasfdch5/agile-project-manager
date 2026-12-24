package com.ensa.agile.controller;

import com.ensa.agile.dto.SprintRequestDTO;
import com.ensa.agile.dto.SprintResponseDTO;
import com.ensa.agile.dto.UserStoryResponseDTO;
import com.ensa.agile.service.SprintService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@SecurityRequirement(name = "bearerAuth")
public class SprintController {

    private final SprintService sprintService;

    public SprintController(SprintService sprintService) {
        this.sprintService = sprintService;
    }

    @PostMapping("/api/projects/{projectId}/sprints")
    public ResponseEntity<SprintResponseDTO> createSprint(
            @PathVariable Long projectId,
            @Valid @RequestBody SprintRequestDTO request) {

        SprintResponseDTO response = sprintService.createSprint(projectId, request);

        return ResponseEntity
                .created(URI.create("/api/sprints/" + response.getId()))
                .body(response);
    }

    @GetMapping("/api/projects/{projectId}/sprints")
    public ResponseEntity<List<SprintResponseDTO>> getSprints(
            @PathVariable Long projectId) {

        return ResponseEntity.ok(
                sprintService.getSprintsByProject(projectId)
        );
    }

    @GetMapping("/api/sprints/{sprintId}")
    public ResponseEntity<SprintResponseDTO> getSprintById(
            @PathVariable Long sprintId) {

        return ResponseEntity.ok(
                sprintService.getSprintById(sprintId)
        );
    }

    @PatchMapping("/api/sprints/{sprintId}/activate")
    public ResponseEntity<SprintResponseDTO> activateSprint(
            @PathVariable Long sprintId) {

        return ResponseEntity.ok(
                sprintService.activateSprint(sprintId)
        );
    }

    @PostMapping("/api/sprints/{sprintId}/user-stories/{storyId}")
    public ResponseEntity<UserStoryResponseDTO> addUserStoryToSprint(
            @PathVariable Long sprintId,
            @PathVariable Long storyId) {

        return ResponseEntity.ok(
                sprintService.addUserStoryToSprint(sprintId, storyId)
        );
    }

    @DeleteMapping("/api/sprints/{sprintId}/user-stories/{storyId}")
    public ResponseEntity<Void> removeUserStoryFromSprint(
            @PathVariable Long sprintId,
            @PathVariable Long storyId) {

        sprintService.removeUserStoryFromSprint(sprintId, storyId);
        return ResponseEntity.noContent().build();
    }
}