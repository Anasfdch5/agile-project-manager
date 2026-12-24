package com.ensa.agile.service.impl;

import com.ensa.agile.dto.TaskResponseDTO;
import com.ensa.agile.entity.ProductBacklog;
import com.ensa.agile.entity.Project;
import com.ensa.agile.entity.ProjectMember;
import com.ensa.agile.entity.Task;
import com.ensa.agile.entity.User;
import com.ensa.agile.entity.UserStory;
import com.ensa.agile.enums.Role;
import com.ensa.agile.mapper.TaskMapper;
import com.ensa.agile.repository.ProjectMemberRepo;
import com.ensa.agile.repository.TaskRepo;
import com.ensa.agile.repository.UserRepository;
import com.ensa.agile.repository.UserStoryRepo;
import com.ensa.agile.security.ProjectAccessService;
import com.ensa.agile.service.strategy.DeveloperAssignmentStrategy;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskServiceImplTest {

    @Mock
    private TaskRepo taskRepo;

    @Mock
    private UserStoryRepo userStoryRepo;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ProjectMemberRepo projectMemberRepo;

    @Mock
    private ProjectAccessService projectAccessService;

    @Mock
    private TaskMapper taskMapper;

    @Mock
    private DeveloperAssignmentStrategy developerAssignmentStrategy;

    @InjectMocks
    private TaskServiceImpl taskService;

    @Test
    void autoAssignDeveloper_delegatesToStrategyAndSavesChosenDeveloper() {
        Project project = new Project();
        project.setId(1L);

        ProductBacklog backlog = new ProductBacklog();
        backlog.setProject(project);

        UserStory story = new UserStory();
        story.setId(10L);
        story.setProductBacklog(backlog);

        Task task = new Task();
        task.setId(100L);
        task.setUserStory(story);

        User devFree = new User();
        devFree.setId(3L);
        devFree.setNomUtilisateur("dev_free");
        devFree.setDisponible(true);
        devFree.setCompetences(Set.of("spring boot"));

        ProjectMember member = new ProjectMember();
        member.setUser(devFree);
        member.setRole(Role.DEVELOPER);

        TaskResponseDTO expected = TaskResponseDTO.builder()
                .id(100L)
                .assigneeId(3L)
                .assigneeNomUtilisateur("dev_free")
                .build();

        when(taskRepo.findById(100L))
                .thenReturn(Optional.of(task));

        when(projectMemberRepo.findByProjectId(1L))
                .thenReturn(List.of(member));

        when(developerAssignmentStrategy.chooseDeveloper(
                List.of(member),
                "spring"
        )).thenReturn(Optional.of(devFree));

        when(taskRepo.save(task))
                .thenReturn(task);

        when(taskMapper.toResponseDTO(task))
                .thenReturn(expected);

        TaskResponseDTO actual =
                taskService.autoAssignDeveloper(100L, "spring");

        assertEquals(3L, actual.getAssigneeId());
        assertEquals("dev_free", actual.getAssigneeNomUtilisateur());
        assertEquals(devFree, task.getAssignee());

        verify(projectAccessService).requireAnyRole(
                1L,
                Role.SCRUM_MASTER,
                Role.PRODUCT_OWNER
        );

        verify(developerAssignmentStrategy).chooseDeveloper(
                List.of(member),
                "spring"
        );

        verify(taskRepo).save(task);
    }
}