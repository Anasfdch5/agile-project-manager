package com.ensa.agile.dto;

import com.ensa.agile.enums.MoscowPriority;
import com.ensa.agile.enums.WorkItemStatus;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class UserStoryRequestDTO {

    @NotBlank(message = "Le titre de la User Story est obligatoire")
    @Size(max = 255, message = "Le titre ne doit pas dépasser 255 caractères")
    private String titre;

    @Size(max = 1000, message = "La description ne doit pas dépasser 1000 caractères")
    private String description;

    @Size(max = 2000, message = "Les critères d'acceptation ne doivent pas dépasser 2000 caractères")
    private String criteresAcceptation;

    @Min(value = 1, message = "Les points d'histoire doivent être supérieurs ou égaux à 1")
    private Integer pointsHistoire;

    @Min(value = 0, message = "La valeur métier doit être positive")
    private Integer valeurMetier;

    @Min(value = 0, message = "L'urgence / délai temporel doit être positif")
    private Integer urgence;

    @Min(value = 0, message = "La réduction de risque / opportunité doit être positive")
    private Integer reductionRisque;

    private MoscowPriority priorite;

    private WorkItemStatus statut;

    private Long epicId;

    private Long sprintBacklogId;
}
