package com.ensa.agile.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SprintReportDTO {

    private Long sprintId;
    private String nomSprint;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private boolean actif;
    private int totalUserStories;
    private int userStoriesTerminees;
    private int totalPointsHistoire;
    private int pointsHistoireTermines;
    private int pointsHistoireRestants;
    private double pourcentageAvancement;
    private Map<String, Long> repartitionStatuts;
}
