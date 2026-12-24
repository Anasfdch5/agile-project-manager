package com.ensa.agile.dto;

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
public class TaskResponseDTO {

    private Long id;
    private String titre;
    private String description;
    private WorkItemStatus statut;
    private Double heuresEstimees;
    private Long userStoryId;
    private Long assigneeId;
    private String assigneeNomUtilisateur;
}
