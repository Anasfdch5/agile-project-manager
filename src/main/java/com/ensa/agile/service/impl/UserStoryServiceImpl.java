package com.ensa.agile.service.impl;

import com.ensa.agile.dto.PageResponseDTO;
import com.ensa.agile.dto.UserStoryRequestDTO;
import com.ensa.agile.dto.UserStoryResponseDTO;
import com.ensa.agile.entity.Epic;
import com.ensa.agile.entity.ProductBacklog;
import com.ensa.agile.entity.SprintBacklog;
import com.ensa.agile.entity.UserStory;
import com.ensa.agile.enums.MoscowPriority;
import com.ensa.agile.enums.Role;
import com.ensa.agile.enums.WorkItemStatus;
import com.ensa.agile.exception.ResourceNotFoundException;
import com.ensa.agile.mapper.UserStoryMapper;
import com.ensa.agile.repository.EpicRepo;
import com.ensa.agile.repository.ProductBacklogRepo;
import com.ensa.agile.repository.SprintBacklogRepo;
import com.ensa.agile.repository.UserStoryRepo;
import com.ensa.agile.security.ProjectAccessService;
import com.ensa.agile.service.UserStoryService;
import com.ensa.agile.util.PaginationUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
@Transactional
public class UserStoryServiceImpl implements UserStoryService {

    private static final Set<String> ALLOWED_SORT_PROPERTIES = Set.of(
            "id",
            "titre",
            "pointsHistoire",
            "valeurMetier",
            "urgence",
            "reductionRisque",
            "scoreWSJF",
            "priorite",
            "statut"
    );

    private final UserStoryRepo userStoryRepo;
    private final ProductBacklogRepo productBacklogRepo;
    private final EpicRepo epicRepo;
    private final SprintBacklogRepo sprintBacklogRepo;
    private final ProjectAccessService projectAccessService;
    private final UserStoryMapper userStoryMapper;

    public UserStoryServiceImpl(UserStoryRepo userStoryRepo,
                                ProductBacklogRepo productBacklogRepo,
                                EpicRepo epicRepo,
                                SprintBacklogRepo sprintBacklogRepo,
                                ProjectAccessService projectAccessService,
                                UserStoryMapper userStoryMapper) {
        this.userStoryRepo = userStoryRepo;
        this.productBacklogRepo = productBacklogRepo;
        this.epicRepo = epicRepo;
        this.sprintBacklogRepo = sprintBacklogRepo;
        this.projectAccessService = projectAccessService;
        this.userStoryMapper = userStoryMapper;
    }

    @Override
    public UserStoryResponseDTO createUserStory(
            Long projectId,
            UserStoryRequestDTO request) {

        projectAccessService.requireAnyRole(projectId, Role.PRODUCT_OWNER);

        ProductBacklog backlog = productBacklogRepo.findByProjectId(projectId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product Backlog introuvable pour le projet : " + projectId
                ));

        UserStory story = userStoryMapper.toEntity(request);
        story.setProductBacklog(backlog);
        story.setPriorite(
                request.getPriorite() != null
                        ? request.getPriorite()
                        : MoscowPriority.SHOULD_HAVE
        );
        story.setStatut(
                request.getStatut() != null
                        ? request.getStatut()
                        : WorkItemStatus.TO_DO
        );

        applyRelations(story, request, projectId);
        story.setScoreWSJF(computeWsjf(story));

        return userStoryMapper.toResponseDTO(userStoryRepo.save(story));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<UserStoryResponseDTO> getBacklogStories(
            Long projectId,
            WorkItemStatus statut,
            String keyword,
            Pageable pageable) {

        projectAccessService.requireMember(projectId);

        ProductBacklog backlog = productBacklogRepo.findByProjectId(projectId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product Backlog introuvable pour le projet : " + projectId
                ));

        Pageable safePageable = PaginationUtils.validate(
                pageable,
                ALLOWED_SORT_PROPERTIES
        );

        String normalizedKeyword = keyword == null || keyword.isBlank()
                ? null
                : keyword.trim();

        Page<UserStory> stories = userStoryRepo.searchBacklogStories(
                backlog.getId(),
                statut,
                normalizedKeyword,
                safePageable
        );

        return PageResponseDTO.from(
                stories.map(userStoryMapper::toResponseDTO)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserStoryResponseDTO> getStoriesByEpic(Long epicId) {
        Epic epic = epicRepo.findById(epicId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Epic introuvable avec l'id : " + epicId
                ));

        projectAccessService.requireMember(getProjectId(epic));

        return userStoryMapper.toResponseDTOList(
                userStoryRepo.findByEpicId(epicId)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public UserStoryResponseDTO getUserStoryById(Long storyId) {
        UserStory story = findStoryById(storyId);

        projectAccessService.requireMember(getProjectId(story));

        return userStoryMapper.toResponseDTO(story);
    }

    @Override
    public UserStoryResponseDTO updateUserStory(
            Long storyId,
            UserStoryRequestDTO request) {

        UserStory story = findStoryById(storyId);
        Long projectId = getProjectId(story);

        projectAccessService.requireAnyRole(projectId, Role.PRODUCT_OWNER);

        userStoryMapper.updateEntityFromDTO(request, story);
        applyRelations(story, request, projectId);

        if (story.getPriorite() == null) {
            story.setPriorite(MoscowPriority.SHOULD_HAVE);
        }

        if (story.getStatut() == null) {
            story.setStatut(WorkItemStatus.TO_DO);
        }

        story.setScoreWSJF(computeWsjf(story));

        return userStoryMapper.toResponseDTO(userStoryRepo.save(story));
    }

    @Override
    public void deleteUserStory(Long storyId) {
        UserStory story = findStoryById(storyId);
        Long projectId = getProjectId(story);

        projectAccessService.requireAnyRole(projectId, Role.PRODUCT_OWNER);

        userStoryRepo.delete(story);
    }

    private void applyRelations(
            UserStory story,
            UserStoryRequestDTO request,
            Long projectId) {

        if (request.getEpicId() != null) {
            Epic epic = epicRepo.findById(request.getEpicId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Epic introuvable avec l'id : " + request.getEpicId()
                    ));

            if (!getProjectId(epic).equals(projectId)) {
                throw new IllegalArgumentException(
                        "L'Epic n'appartient pas au même projet que la User Story"
                );
            }

            story.setEpic(epic);
        } else {
            story.setEpic(null);
        }

        if (request.getSprintBacklogId() != null) {
            SprintBacklog sprint = sprintBacklogRepo
                    .findById(request.getSprintBacklogId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Sprint Backlog introuvable avec l'id : "
                                    + request.getSprintBacklogId()
                    ));

            if (!sprint.getProject().getId().equals(projectId)) {
                throw new IllegalArgumentException(
                        "Le Sprint Backlog n'appartient pas au même projet "
                                + "que la User Story"
                );
            }

            story.setSprintBacklog(sprint);
        } else {
            story.setSprintBacklog(null);
        }
    }

    private Double computeWsjf(UserStory story) {
        int businessValue = story.getValeurMetier() != null
                ? story.getValeurMetier()
                : 0;
        int timeCriticality = story.getUrgence() != null
                ? story.getUrgence()
                : 0;
        int riskReduction = story.getReductionRisque() != null
                ? story.getReductionRisque()
                : 0;
        int costOfDelay = businessValue + timeCriticality + riskReduction;
        int jobSize = story.getPointsHistoire() != null
                && story.getPointsHistoire() > 0
                ? story.getPointsHistoire()
                : 1;

        return (double) costOfDelay / jobSize;
    }

    private Long getProjectId(UserStory story) {
        if (story == null
                || story.getProductBacklog() == null
                || story.getProductBacklog().getProject() == null) {
            throw new IllegalStateException(
                    "La User Story n'est pas rattachée à un projet"
            );
        }

        return story.getProductBacklog().getProject().getId();
    }

    private Long getProjectId(Epic epic) {
        if (epic == null
                || epic.getProductBacklog() == null
                || epic.getProductBacklog().getProject() == null) {
            throw new IllegalStateException(
                    "L'Epic n'est pas rattaché à un projet"
            );
        }

        return epic.getProductBacklog().getProject().getId();
    }

    private UserStory findStoryById(Long storyId) {
        return userStoryRepo.findById(storyId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User Story introuvable avec l'id : " + storyId
                ));
    }
}