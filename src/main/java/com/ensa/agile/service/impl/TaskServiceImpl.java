package com.ensa.agile.service.impl;

import com.ensa.agile.dto.PageResponseDTO;
import com.ensa.agile.dto.TaskRequestDTO;
import com.ensa.agile.dto.TaskResponseDTO;
import com.ensa.agile.entity.ProjectMember;
import com.ensa.agile.entity.Task;
import com.ensa.agile.entity.User;
import com.ensa.agile.entity.UserStory;
import com.ensa.agile.enums.Role;
import com.ensa.agile.enums.WorkItemStatus;
import com.ensa.agile.exception.ResourceNotFoundException;
import com.ensa.agile.mapper.TaskMapper;
import com.ensa.agile.repository.ProjectMemberRepo;
import com.ensa.agile.repository.TaskRepo;
import com.ensa.agile.repository.UserRepository;
import com.ensa.agile.repository.UserStoryRepo;
import com.ensa.agile.security.ProjectAccessService;
import com.ensa.agile.service.TaskService;
import com.ensa.agile.service.strategy.DeveloperAssignmentStrategy;
import com.ensa.agile.util.PaginationUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Set;

@Service
@Transactional
public class TaskServiceImpl implements TaskService {

    private static final Set<String> ALLOWED_SORT_PROPERTIES = Set.of(
            "id",
            "titre",
            "statut",
            "heuresEstimees"
    );

    private final TaskRepo taskRepo;
    private final UserStoryRepo userStoryRepo;
    private final UserRepository userRepository;
    private final ProjectMemberRepo projectMemberRepo;
    private final ProjectAccessService projectAccessService;
    private final TaskMapper taskMapper;
    private final DeveloperAssignmentStrategy developerAssignmentStrategy;

    public TaskServiceImpl(
            TaskRepo taskRepo,
            UserStoryRepo userStoryRepo,
            UserRepository userRepository,
            ProjectMemberRepo projectMemberRepo,
            ProjectAccessService projectAccessService,
            TaskMapper taskMapper,
            DeveloperAssignmentStrategy developerAssignmentStrategy) {

        this.taskRepo = taskRepo;
        this.userStoryRepo = userStoryRepo;
        this.userRepository = userRepository;
        this.projectMemberRepo = projectMemberRepo;
        this.projectAccessService = projectAccessService;
        this.taskMapper = taskMapper;
        this.developerAssignmentStrategy = developerAssignmentStrategy;
    }

    @Override
    public TaskResponseDTO createTask(Long storyId, TaskRequestDTO request) {
        UserStory story = findStoryById(storyId);
        Long projectId = getProjectId(story);

        projectAccessService.requireAnyRole(
                projectId,
                Role.DEVELOPER,
                Role.SCRUM_MASTER,
                Role.PRODUCT_OWNER
        );

        Task task = taskMapper.toEntity(request);
        task.setUserStory(story);
        task.setStatut(
                request.getStatut() != null
                        ? request.getStatut()
                        : WorkItemStatus.TO_DO
        );

        if (request.getAssigneeId() != null) {
            task.setAssignee(
                    resolveDeveloperAssignee(projectId, request.getAssigneeId())
            );
        } else {
            task.setAssignee(null);
        }

        return taskMapper.toResponseDTO(taskRepo.save(task));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<TaskResponseDTO> getTasksByUserStory(
            Long storyId,
            Pageable pageable) {

        UserStory story = findStoryById(storyId);

        projectAccessService.requireMember(getProjectId(story));

        Pageable safePageable = PaginationUtils.validate(
                pageable,
                ALLOWED_SORT_PROPERTIES
        );

        Page<Task> tasks = taskRepo.findByUserStoryId(
                storyId,
                safePageable
        );

        return PageResponseDTO.from(
                tasks.map(taskMapper::toResponseDTO)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public TaskResponseDTO getTaskById(Long taskId) {
        Task task = findTaskById(taskId);

        projectAccessService.requireMember(
                getProjectId(task.getUserStory())
        );

        return taskMapper.toResponseDTO(task);
    }

    @Override
    public TaskResponseDTO updateTask(Long taskId, TaskRequestDTO request) {
        Task task = findTaskById(taskId);
        Long projectId = getProjectId(task.getUserStory());

        requireCanModifyTask(task, projectId);

        WorkItemStatus previousStatus = task.getStatut();

        taskMapper.updateEntityFromDTO(request, task);

        if (request.getStatut() == null) {
            task.setStatut(
                    previousStatus != null
                            ? previousStatus
                            : WorkItemStatus.TO_DO
            );
        }

        if (request.getAssigneeId() != null) {
            task.setAssignee(
                    resolveDeveloperAssignee(projectId, request.getAssigneeId())
            );
        } else {
            task.setAssignee(null);
        }

        return taskMapper.toResponseDTO(taskRepo.save(task));
    }

    @Override
    public TaskResponseDTO updateTaskStatus(Long taskId, WorkItemStatus statut) {
        if (statut == null) {
            throw new IllegalArgumentException(
                    "Le statut de la tâche est obligatoire"
            );
        }

        Task task = findTaskById(taskId);
        Long projectId = getProjectId(task.getUserStory());

        requireCanModifyTask(task, projectId);

        task.setStatut(statut);

        return taskMapper.toResponseDTO(taskRepo.save(task));
    }

    @Override
    public TaskResponseDTO autoAssignDeveloper(
            Long taskId,
            String requiredSkill) {

        Task task = findTaskById(taskId);
        Long projectId = getProjectId(task.getUserStory());

        projectAccessService.requireAnyRole(
                projectId,
                Role.SCRUM_MASTER,
                Role.PRODUCT_OWNER
        );

        User bestCandidate = developerAssignmentStrategy
                .chooseDeveloper(
                        projectMemberRepo.findByProjectId(projectId),
                        requiredSkill
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Aucun développeur disponible correspondant "
                                + "au besoin pour la tâche " + taskId
                ));

        task.setAssignee(bestCandidate);

        return taskMapper.toResponseDTO(taskRepo.save(task));
    }

    @Override
    public void deleteTask(Long taskId) {
        Task task = findTaskById(taskId);
        Long projectId = getProjectId(task.getUserStory());

        requireCanModifyTask(task, projectId);

        taskRepo.delete(task);
    }

    private void requireCanModifyTask(Task task, Long projectId) {
        ProjectMember actor = projectAccessService.requireAnyRole(
                projectId,
                Role.DEVELOPER,
                Role.SCRUM_MASTER
        );

        if (actor.getRole() == Role.SCRUM_MASTER) {
            return;
        }

        User assignee = task.getAssignee();

        if (assignee != null
                && assignee.getId().equals(actor.getUser().getId())) {
            return;
        }

        throw new AccessDeniedException(
                "Seul le développeur assigné ou le Scrum Master "
                        + "peut modifier cette tâche"
        );
    }

    private User resolveDeveloperAssignee(Long projectId, Long assigneeId) {
        User assignee = userRepository.findById(assigneeId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Utilisateur introuvable avec l'id : " + assigneeId
                ));

        ProjectMember membership = projectMemberRepo
                .findByUserIdAndProjectId(assignee.getId(), projectId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "L'utilisateur " + assigneeId
                                + " n'est pas membre du projet " + projectId
                ));

        if (membership.getRole() != Role.DEVELOPER) {
            throw new IllegalArgumentException(
                    "Seul un membre avec le rôle DEVELOPER "
                            + "peut être assigné à une tâche"
            );
        }

        return assignee;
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

    private UserStory findStoryById(Long storyId) {
        return userStoryRepo.findById(storyId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User Story introuvable avec l'id : " + storyId
                ));
    }

    private Task findTaskById(Long taskId) {
        return taskRepo.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Tâche introuvable avec l'id : " + taskId
                ));
    }
}