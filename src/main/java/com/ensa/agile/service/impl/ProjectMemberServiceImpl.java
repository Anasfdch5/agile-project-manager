package com.ensa.agile.service.impl;

import com.ensa.agile.dto.ProjectMemberRequestDTO;
import com.ensa.agile.dto.ProjectMemberResponseDTO;
import com.ensa.agile.entity.Project;
import com.ensa.agile.entity.ProjectMember;
import com.ensa.agile.entity.User;
import com.ensa.agile.enums.Role;
import com.ensa.agile.exception.ResourceNotFoundException;
import com.ensa.agile.repository.ProjectMemberRepo;
import com.ensa.agile.repository.ProjectRepository;
import com.ensa.agile.repository.UserRepository;
import com.ensa.agile.security.ProjectAccessService;
import com.ensa.agile.service.ProjectMemberService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ProjectMemberServiceImpl implements ProjectMemberService {

    private final ProjectMemberRepo projectMemberRepo;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final ProjectAccessService projectAccessService;

    public ProjectMemberServiceImpl(
            ProjectMemberRepo projectMemberRepo,
            ProjectRepository projectRepository,
            UserRepository userRepository,
            ProjectAccessService projectAccessService) {

        this.projectMemberRepo = projectMemberRepo;
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
        this.projectAccessService = projectAccessService;
    }

    @Override
    public AddOrUpdateMemberResult addOrUpdateMember(
            Long projectId,
            ProjectMemberRequestDTO request) {

        ProjectMember actor = projectAccessService.requireAnyRole(
                projectId,
                Role.PRODUCT_OWNER,
                Role.SCRUM_MASTER
        );

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Projet introuvable avec l'id : " + projectId
                ));

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Utilisateur introuvable avec l'id : " + request.getUserId()
                ));

        Optional<ProjectMember> existingMember =
                projectMemberRepo.findByUserIdAndProjectId(
                        user.getId(),
                        project.getId()
                );

        boolean created = existingMember.isEmpty();

        boolean targetIsProductOwner = existingMember
                .map(member -> member.getRole() == Role.PRODUCT_OWNER)
                .orElse(false);

        boolean requestedProductOwner =
                request.getRole() == Role.PRODUCT_OWNER;

        if (actor.getRole() != Role.PRODUCT_OWNER
                && (targetIsProductOwner || requestedProductOwner)) {

            throw new AccessDeniedException(
                    "Seul un Product Owner peut attribuer ou modifier "
                            + "le rôle Product Owner"
            );
        }

        if (targetIsProductOwner
                && !requestedProductOwner
                && projectMemberRepo.countByProjectIdAndRole(
                projectId,
                Role.PRODUCT_OWNER) <= 1) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Impossible de retirer le rôle du dernier "
                            + "Product Owner du projet"
            );
        }

        ProjectMember member = existingMember.orElseGet(() -> {
            ProjectMember newMember = new ProjectMember();
            newMember.setProject(project);
            newMember.setUser(user);
            return newMember;
        });

        member.setRole(request.getRole());

        ProjectMember savedMember = projectMemberRepo.save(member);

        return new AddOrUpdateMemberResult(
                toResponseDTO(savedMember),
                created
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectMemberResponseDTO> getMembersByProject(Long projectId) {
        projectAccessService.requireMember(projectId);

        return projectMemberRepo.findByProjectId(projectId)
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Override
    public void removeMember(Long projectId, Long memberId) {
        projectAccessService.requireAnyRole(
                projectId,
                Role.PRODUCT_OWNER
        );

        ProjectMember member = projectMemberRepo.findById(memberId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Membre introuvable avec l'id : " + memberId
                ));

        if (!member.getProject().getId().equals(projectId)) {
            throw new ResourceNotFoundException(
                    "Membre " + memberId
                            + " introuvable dans le projet " + projectId
            );
        }

        if (member.getRole() == Role.PRODUCT_OWNER
                && projectMemberRepo.countByProjectIdAndRole(
                projectId,
                Role.PRODUCT_OWNER) <= 1) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Impossible de supprimer le dernier "
                            + "Product Owner du projet"
            );
        }

        projectMemberRepo.delete(member);
    }

    private ProjectMemberResponseDTO toResponseDTO(ProjectMember member) {
        return ProjectMemberResponseDTO.builder()
                .id(member.getId())
                .projectId(member.getProject().getId())
                .userId(member.getUser().getId())
                .nomUtilisateur(member.getUser().getNomUtilisateur())
                .email(member.getUser().getEmail())
                .role(member.getRole())
                .build();
    }
}