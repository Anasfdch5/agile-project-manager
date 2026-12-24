package com.ensa.agile.controller;

import com.ensa.agile.dto.ProjectMemberRequestDTO;
import com.ensa.agile.dto.ProjectMemberResponseDTO;
import com.ensa.agile.service.ProjectMemberService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/projects/{projectId}/members")
@SecurityRequirement(name = "bearerAuth")
public class ProjectMemberController {

    private final ProjectMemberService projectMemberService;

    public ProjectMemberController(ProjectMemberService projectMemberService) {
        this.projectMemberService = projectMemberService;
    }

    @PostMapping
    public ResponseEntity<ProjectMemberResponseDTO> addOrUpdateMember(
            @PathVariable Long projectId,
            @Valid @RequestBody ProjectMemberRequestDTO request) {

        var result = projectMemberService.addOrUpdateMember(projectId, request);
        ProjectMemberResponseDTO response = result.member();

        if (result.created()) {
            return ResponseEntity
                    .created(URI.create("/api/projects/" + projectId + "/members/" + response.getId()))
                    .body(response);
        }

        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<ProjectMemberResponseDTO>> getMembers(
            @PathVariable Long projectId) {

        return ResponseEntity.ok(
                projectMemberService.getMembersByProject(projectId)
        );
    }

    @DeleteMapping("/{memberId}")
    public ResponseEntity<Void> removeMember(
            @PathVariable Long projectId,
            @PathVariable Long memberId) {

        projectMemberService.removeMember(projectId, memberId);
        return ResponseEntity.noContent().build();
    }
}