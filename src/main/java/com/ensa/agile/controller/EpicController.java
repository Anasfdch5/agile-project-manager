package com.ensa.agile.controller;

import com.ensa.agile.dto.EpicRequestDTO;
import com.ensa.agile.dto.EpicResponseDTO;
import com.ensa.agile.service.EpicService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@SecurityRequirement(name = "bearerAuth")
public class EpicController {

    private final EpicService epicService;

    public EpicController(EpicService epicService) {
        this.epicService = epicService;
    }

    @PostMapping("/api/projects/{projectId}/epics")
    public ResponseEntity<EpicResponseDTO> createEpic(
            @PathVariable Long projectId,
            @Valid @RequestBody EpicRequestDTO request) {
        EpicResponseDTO response = epicService.createEpic(projectId, request);
        return ResponseEntity.created(URI.create("/api/epics/" + response.getId())).body(response);
    }

    @GetMapping("/api/projects/{projectId}/epics")
    public ResponseEntity<List<EpicResponseDTO>> getEpicsByProject(@PathVariable Long projectId) {
        List<EpicResponseDTO> epics = epicService.getEpicsByProject(projectId);
        return epics.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(epics);
    }

    @GetMapping("/api/epics/{epicId}")
    public ResponseEntity<EpicResponseDTO> getEpicById(@PathVariable Long epicId) {
        return ResponseEntity.ok(epicService.getEpicById(epicId));
    }

    @PutMapping("/api/epics/{epicId}")
    public ResponseEntity<EpicResponseDTO> updateEpic(
            @PathVariable Long epicId,
            @Valid @RequestBody EpicRequestDTO request) {
        return ResponseEntity.ok(epicService.updateEpic(epicId, request));
    }

    @DeleteMapping("/api/epics/{epicId}")
    public ResponseEntity<Void> deleteEpic(@PathVariable Long epicId) {
        epicService.deleteEpic(epicId);
        return ResponseEntity.noContent().build();
    }
}