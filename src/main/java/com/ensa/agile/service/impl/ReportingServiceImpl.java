package com.ensa.agile.service.impl;

import com.ensa.agile.dto.SprintReportDTO;
import com.ensa.agile.entity.SprintBacklog;
import com.ensa.agile.entity.UserStory;
import com.ensa.agile.enums.WorkItemStatus;
import com.ensa.agile.exception.ResourceNotFoundException;
import com.ensa.agile.repository.SprintBacklogRepo;
import com.ensa.agile.repository.UserStoryRepo;
import com.ensa.agile.security.ProjectAccessService;
import com.ensa.agile.service.ReportingService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class ReportingServiceImpl implements ReportingService {

    private final SprintBacklogRepo sprintBacklogRepo;
    private final UserStoryRepo userStoryRepo;
    private final ProjectAccessService projectAccessService;

    public ReportingServiceImpl(SprintBacklogRepo sprintBacklogRepo,
                                UserStoryRepo userStoryRepo,
                                ProjectAccessService projectAccessService) {
        this.sprintBacklogRepo = sprintBacklogRepo;
        this.userStoryRepo = userStoryRepo;
        this.projectAccessService = projectAccessService;
    }

    @Override
    public SprintReportDTO getSprintReport(Long sprintId) {
        SprintBacklog sprint = sprintBacklogRepo.findById(sprintId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Sprint Backlog introuvable avec l'id : " + sprintId));

        projectAccessService.requireMember(sprint.getProject().getId());
        return buildReport(sprint);
    }

    @Override
    public List<SprintReportDTO> getProjectSprintHistory(Long projectId) {
        projectAccessService.requireMember(projectId);
        return sprintBacklogRepo.findByProjectIdOrderByDateDebutAsc(projectId).stream()
                .map(this::buildReport)
                .toList();
    }

    private SprintReportDTO buildReport(SprintBacklog sprint) {
        List<UserStory> stories = userStoryRepo.findBySprintBacklogId(sprint.getId());

        Map<WorkItemStatus, Long> counts = new EnumMap<>(WorkItemStatus.class);
        for (WorkItemStatus status : WorkItemStatus.values()) {
            counts.put(status, 0L);
        }

        int totalPoints = 0;
        int donePoints = 0;
        int doneStories = 0;

        for (UserStory story : stories) {
            WorkItemStatus status = story.getStatut() != null ? story.getStatut() : WorkItemStatus.TO_DO;
            counts.put(status, counts.get(status) + 1);

            int points = story.getPointsHistoire() != null ? story.getPointsHistoire() : 0;
            totalPoints += points;

            if (status == WorkItemStatus.DONE) {
                doneStories++;
                donePoints += points;
            }
        }

        int remainingPoints = Math.max(0, totalPoints - donePoints);
        double progress = totalPoints == 0
                ? 0.0
                : Math.round((donePoints * 10000.0) / totalPoints) / 100.0;

        Map<String, Long> statusMap = new LinkedHashMap<>();
        for (Map.Entry<WorkItemStatus, Long> entry : counts.entrySet()) {
            statusMap.put(entry.getKey().name(), entry.getValue());
        }

        return SprintReportDTO.builder()
                .sprintId(sprint.getId())
                .nomSprint(sprint.getNom())
                .dateDebut(sprint.getDateDebut())
                .dateFin(sprint.getDateFin())
                .actif(sprint.isActif())
                .totalUserStories(stories.size())
                .userStoriesTerminees(doneStories)
                .totalPointsHistoire(totalPoints)
                .pointsHistoireTermines(donePoints)
                .pointsHistoireRestants(remainingPoints)
                .pourcentageAvancement(progress)
                .repartitionStatuts(statusMap)
                .build();
    }
}
