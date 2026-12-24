package com.ensa.agile.dto;

import com.ensa.agile.enums.MoscowPriority;
import com.ensa.agile.enums.WorkItemStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserStoryResponseDTO {

    private Long id;
    private String titre;
    private String description;
    private String criteresAcceptation;
    private Integer pointsHistoire;
    private Integer valeurMetier;
    private Integer urgence;
    private Integer reductionRisque;
    private Double scoreWSJF;
    private MoscowPriority priorite;
    private WorkItemStatus statut;
    private Long productBacklogId;
    private Long epicId;
    private Long sprintBacklogId;
    private int nombreTaches;
}