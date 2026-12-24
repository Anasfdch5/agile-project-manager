package com.ensa.agile.dto;

import com.ensa.agile.enums.WorkItemStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class TaskRequestDTO {

    @NotBlank(message = "Le titre de la tâche est obligatoire")
    @Size(max = 255, message = "Le titre ne doit pas dépasser 255 caractères")
    private String titre;

    @Size(max = 1000, message = "La description ne doit pas dépasser 1000 caractères")
    private String description;

    private WorkItemStatus statut;

    @PositiveOrZero(message = "Les heures estimées doivent être positives ou nulles")
    private Double heuresEstimees;

    private Long assigneeId;
}
