package com.ensa.agile.service.impl;

import com.ensa.agile.dto.SprintRequestDTO;
import com.ensa.agile.dto.SprintResponseDTO;
import com.ensa.agile.dto.UserStoryResponseDTO;
import com.ensa.agile.entity.Project;
import com.ensa.agile.entity.SprintBacklog;
import com.ensa.agile.entity.UserStory;
import com.ensa.agile.enums.Role;
import com.ensa.agile.enums.WorkItemStatus;
import com.ensa.agile.exception.ResourceNotFoundException;
import com.ensa.agile.mapper.SprintMapper;
import com.ensa.agile.mapper.UserStoryMapper;
import com.ensa.agile.repository.ProjectRepository;
import com.ensa.agile.repository.SprintBacklogRepo;
import com.ensa.agile.repository.UserStoryRepo;
import com.ensa.agile.security.ProjectAccessService;
import com.ensa.agile.service.SprintService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class SprintServiceImpl implements SprintService {

    private final SprintBacklogRepo sprintBacklogRepo;
    private final ProjectRepository projectRepository;
    private final UserStoryRepo userStoryRepo;
    private final ProjectAccessService projectAccessService;
    private final SprintMapper sprintMapper;
    private final UserStoryMapper userStoryMapper;

    public SprintServiceImpl(SprintBacklogRepo sprintBacklogRepo,
                             ProjectRepository projectRepository,
                             UserStoryRepo userStoryRepo,
                             ProjectAccessService projectAccessService,
                             SprintMapper sprintMapper,
                             UserStoryMapper userStoryMapper) {
        this.sprintBacklogRepo = sprintBacklogRepo;
        this.projectRepository = projectRepository;
        this.userStoryRepo = userStoryRepo;
        this.projectAccessService = projectAccessService;
        this.sprintMapper = sprintMapper;
        this.userStoryMapper = userStoryMapper;
    }

    @Override
    public SprintResponseDTO createSprint(Long projectId, SprintRequestDTO request) {
        projectAccessService.requireAnyRole(projectId, Role.SCRUM_MASTER);

        if (request.getDateDebut() == null || request.getDateFin() == null) {
            throw new IllegalArgumentException(
                    "La date de début et la date de fin du sprint sont obligatoires"
            );
        }

        if (request.getDateFin().isBefore(request.getDateDebut())) {
            throw new IllegalArgumentException(
                    "La date de fin doit être postérieure ou égale à la date de début"
            );
        }

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Projet introuvable avec l'id : " + projectId
                ));

        boolean overlapsExistingSprint =
                sprintBacklogRepo.findByProjectIdOrderByDateDebutAsc(projectId)
                        .stream()
                        .anyMatch(existing ->
                                !request.getDateFin().isBefore(existing.getDateDebut())
                                        && !request.getDateDebut().isAfter(existing.getDateFin())
                        );

        if (overlapsExistingSprint) {
            throw new IllegalStateException(
                    "Les dates du sprint chevauchent un sprint existant du projet"
            );
        }

        SprintBacklog sprint = sprintMapper.toEntity(request);
        sprint.setProject(project);
        sprint.setActif(false);

        if (Boolean.TRUE.equals(request.getActif())) {
            deactivateOtherSprints(projectId, null);
            sprint.setActif(true);
        }

        return toSprintResponse(sprintBacklogRepo.save(sprint));
    }

    @Override
    @Transactional(readOnly = true)
    public List<SprintResponseDTO> getSprintsByProject(Long projectId) {
        projectAccessService.requireMember(projectId);

        return sprintBacklogRepo.findByProjectIdOrderByDateDebutAsc(projectId)
                .stream()
                .map(this::toSprintResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public SprintResponseDTO getSprintById(Long sprintId) {
        SprintBacklog sprint = findSprintById(sprintId);

        projectAccessService.requireMember(
                sprint.getProject().getId()
        );

        return toSprintResponse(sprint);
    }

    @Override
    public SprintResponseDTO activateSprint(Long sprintId) {
        SprintBacklog sprint = findSprintById(sprintId);
        Long projectId = sprint.getProject().getId();

        projectAccessService.requireAnyRole(projectId, Role.SCRUM_MASTER);

        deactivateOtherSprints(projectId, sprint.getId());
        sprint.setActif(true);

        return toSprintResponse(sprintBacklogRepo.save(sprint));
    }

    @Override
    public UserStoryResponseDTO addUserStoryToSprint(Long sprintId, Long storyId) {
        SprintBacklog sprint = findSprintById(sprintId);
        Long projectId = sprint.getProject().getId();

        projectAccessService.requireAnyRole(
                projectId,
                Role.SCRUM_MASTER,
                Role.PRODUCT_OWNER
        );

        UserStory story = userStoryRepo.findById(storyId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User Story introuvable avec l'id : " + storyId
                ));

        if (story.getProductBacklog() == null
                || story.getProductBacklog().getProject() == null) {
            throw new IllegalStateException(
                    "La User Story n'est pas rattachée à un projet"
            );
        }

        if (!story.getProductBacklog().getProject().getId().equals(projectId)) {
            throw new IllegalArgumentException(
                    "La User Story n'appartient pas au même projet que le Sprint"
            );
        }

        if (story.getSprintBacklog() != null
                && story.getSprintBacklog().getId().equals(sprintId)) {
            return userStoryMapper.toResponseDTO(story);
        }

        if (story.getSprintBacklog() != null) {
            throw new IllegalStateException(
                    "La User Story est déjà affectée à un autre Sprint"
            );
        }

        if (story.getStatut() == WorkItemStatus.DONE) {
            throw new IllegalStateException(
                    "Une User Story terminée ne peut pas être affectée à un Sprint"
            );
        }

        story.setSprintBacklog(sprint);

        return userStoryMapper.toResponseDTO(userStoryRepo.save(story));
    }

    @Override
    public void removeUserStoryFromSprint(Long sprintId, Long storyId) {
        SprintBacklog sprint = findSprintById(sprintId);

        projectAccessService.requireAnyRole(
                sprint.getProject().getId(),
                Role.SCRUM_MASTER,
                Role.PRODUCT_OWNER
        );

        UserStory story = userStoryRepo.findById(storyId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User Story introuvable avec l'id : " + storyId
                ));

        if (story.getSprintBacklog() == null
                || !story.getSprintBacklog().getId().equals(sprintId)) {
            throw new ResourceNotFoundException(
                    "User Story " + storyId
                            + " introuvable dans le Sprint " + sprintId
            );
        }

        story.setSprintBacklog(null);
        userStoryRepo.save(story);
    }

    private void deactivateOtherSprints(Long projectId, Long excludedSprintId) {
        List<SprintBacklog> sprintsToDeactivate =
                sprintBacklogRepo.findByProjectIdAndActifTrue(projectId)
                        .stream()
                        .filter(sprint ->
                                excludedSprintId == null
                                        || !excludedSprintId.equals(sprint.getId()))
                        .toList();

        sprintsToDeactivate.forEach(sprint -> sprint.setActif(false));
        sprintBacklogRepo.saveAll(sprintsToDeactivate);
    }

    private SprintBacklog findSprintById(Long sprintId) {
        return sprintBacklogRepo.findById(sprintId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Sprint Backlog introuvable avec l'id : " + sprintId
                ));
    }

    private SprintResponseDTO toSprintResponse(SprintBacklog sprint) {
        SprintResponseDTO dto = sprintMapper.toResponseDTO(sprint);

        int doneCount = (int) userStoryRepo.countBySprintBacklogIdAndStatut(
                sprint.getId(),
                WorkItemStatus.DONE
        );

        dto.setUserStoriesTerminees(doneCount);
        return dto;
    }
}