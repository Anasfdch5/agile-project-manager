package com.ensa.agile.service.impl;

import com.ensa.agile.dto.SprintReportDTO;
import com.ensa.agile.entity.Project;
import com.ensa.agile.entity.SprintBacklog;
import com.ensa.agile.entity.UserStory;
import com.ensa.agile.enums.WorkItemStatus;
import com.ensa.agile.repository.SprintBacklogRepo;
import com.ensa.agile.repository.UserStoryRepo;
import com.ensa.agile.security.ProjectAccessService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReportingServiceImplTest {

    @Mock
    private SprintBacklogRepo sprintBacklogRepo;

    @Mock
    private UserStoryRepo userStoryRepo;

    @Mock
    private ProjectAccessService projectAccessService;

    @InjectMocks
    private ReportingServiceImpl reportingService;

    @Test
    void getSprintReport_shouldCalculatePointsAndProgress() {
        Project project = new Project();
        project.setId(1L);

        SprintBacklog sprint = new SprintBacklog();
        sprint.setId(5L);
        sprint.setNom("Sprint 1");
        sprint.setDateDebut(LocalDate.of(2026, 12, 1));
        sprint.setDateFin(LocalDate.of(2026, 12, 14));
        sprint.setActif(true);
        sprint.setProject(project);

        UserStory s1 = new UserStory();
        s1.setPointsHistoire(5);
        s1.setStatut(WorkItemStatus.DONE);

        UserStory s2 = new UserStory();
        s2.setPointsHistoire(3);
        s2.setStatut(WorkItemStatus.IN_PROGRESS);

        UserStory s3 = new UserStory();
        s3.setPointsHistoire(2);
        s3.setStatut(WorkItemStatus.TO_DO);

        when(sprintBacklogRepo.findById(5L)).thenReturn(Optional.of(sprint));
        when(userStoryRepo.findBySprintBacklogId(5L)).thenReturn(List.of(s1, s2, s3));

        SprintReportDTO report = reportingService.getSprintReport(5L);

        assertEquals(3, report.getTotalUserStories());
        assertEquals(1, report.getUserStoriesTerminees());
        assertEquals(10, report.getTotalPointsHistoire());
        assertEquals(5, report.getPointsHistoireTermines());
        assertEquals(5, report.getPointsHistoireRestants());
        assertEquals(50.0, report.getPourcentageAvancement());
        verify(projectAccessService).requireMember(1L);
    }
}
