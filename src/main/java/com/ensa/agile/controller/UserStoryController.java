package com.ensa.agile.controller;

import com.ensa.agile.dto.PageResponseDTO;
import com.ensa.agile.dto.UserStoryRequestDTO;
import com.ensa.agile.dto.UserStoryResponseDTO;
import com.ensa.agile.enums.WorkItemStatus;
import com.ensa.agile.service.UserStoryService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@SecurityRequirement(name = "bearerAuth")
public class UserStoryController {

    private final UserStoryService userStoryService;

    public UserStoryController(UserStoryService userStoryService) {
        this.userStoryService = userStoryService;
    }

    @PostMapping("/api/projects/{projectId}/user-stories")
    public ResponseEntity<UserStoryResponseDTO> createUserStory(
            @PathVariable Long projectId,
            @Valid @RequestBody UserStoryRequestDTO request) {
        UserStoryResponseDTO response =
                userStoryService.createUserStory(projectId, request);

        return ResponseEntity
                .created(URI.create("/api/user-stories/" + response.getId()))
                .body(response);
    }

    @GetMapping("/api/projects/{projectId}/backlog")
    public ResponseEntity<PageResponseDTO<UserStoryResponseDTO>> getBacklogStories(
            @PathVariable Long projectId,
            @RequestParam(required = false) WorkItemStatus statut,
            @RequestParam(required = false) String q,
            @PageableDefault(
                    size = 10,
                    sort = "scoreWSJF",
                    direction = Sort.Direction.DESC
            ) Pageable pageable) {

        return ResponseEntity.ok(
                userStoryService.getBacklogStories(
                        projectId,
                        statut,
                        q,
                        pageable
                )
        );
    }

    @GetMapping("/api/epics/{epicId}/user-stories")
    public ResponseEntity<List<UserStoryResponseDTO>> getStoriesByEpic(
            @PathVariable Long epicId) {
        return ResponseEntity.ok(
                userStoryService.getStoriesByEpic(epicId)
        );
    }

    @GetMapping("/api/user-stories/{storyId}")
    public ResponseEntity<UserStoryResponseDTO> getUserStoryById(
            @PathVariable Long storyId) {
        return ResponseEntity.ok(
                userStoryService.getUserStoryById(storyId)
        );
    }

    @PutMapping("/api/user-stories/{storyId}")
    public ResponseEntity<UserStoryResponseDTO> updateUserStory(
            @PathVariable Long storyId,
            @Valid @RequestBody UserStoryRequestDTO request) {
        return ResponseEntity.ok(
                userStoryService.updateUserStory(storyId, request)
        );
    }

    @DeleteMapping("/api/user-stories/{storyId}")
    public ResponseEntity<Void> deleteUserStory(@PathVariable Long storyId) {
        userStoryService.deleteUserStory(storyId);
        return ResponseEntity.noContent().build();
    }
}