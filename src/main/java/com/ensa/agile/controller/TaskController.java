package com.ensa.agile.controller;

import com.ensa.agile.dto.PageResponseDTO;
import com.ensa.agile.dto.TaskRequestDTO;
import com.ensa.agile.dto.TaskResponseDTO;
import com.ensa.agile.enums.WorkItemStatus;
import com.ensa.agile.service.TaskService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@SecurityRequirement(name = "bearerAuth")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping("/api/user-stories/{storyId}/tasks")
    public ResponseEntity<TaskResponseDTO> createTask(
            @PathVariable Long storyId,
            @Valid @RequestBody TaskRequestDTO request) {

        TaskResponseDTO response = taskService.createTask(storyId, request);

        return ResponseEntity
                .created(URI.create("/api/tasks/" + response.getId()))
                .body(response);
    }

    @GetMapping("/api/user-stories/{storyId}/tasks")
    public ResponseEntity<PageResponseDTO<TaskResponseDTO>> getTasks(
            @PathVariable Long storyId,
            @PageableDefault(
                    size = 10,
                    sort = "id",
                    direction = Sort.Direction.ASC
            ) Pageable pageable) {

        return ResponseEntity.ok(
                taskService.getTasksByUserStory(storyId, pageable)
        );
    }

    @GetMapping("/api/tasks/{taskId}")
    public ResponseEntity<TaskResponseDTO> getTaskById(
            @PathVariable Long taskId) {

        return ResponseEntity.ok(
                taskService.getTaskById(taskId)
        );
    }

    @PutMapping("/api/tasks/{taskId}")
    public ResponseEntity<TaskResponseDTO> updateTask(
            @PathVariable Long taskId,
            @Valid @RequestBody TaskRequestDTO request) {

        return ResponseEntity.ok(
                taskService.updateTask(taskId, request)
        );
    }

    @PatchMapping("/api/tasks/{taskId}/status")
    public ResponseEntity<TaskResponseDTO> updateTaskStatus(
            @PathVariable Long taskId,
            @RequestParam WorkItemStatus statut) {

        return ResponseEntity.ok(
                taskService.updateTaskStatus(taskId, statut)
        );
    }

    @PostMapping("/api/tasks/{taskId}/auto-assign")
    public ResponseEntity<TaskResponseDTO> autoAssign(
            @PathVariable Long taskId,
            @RequestParam(required = false) String competence) {

        return ResponseEntity.ok(
                taskService.autoAssignDeveloper(taskId, competence)
        );
    }

    @DeleteMapping("/api/tasks/{taskId}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long taskId) {
        taskService.deleteTask(taskId);
        return ResponseEntity.noContent().build();
    }
}