package com.ensa.agile.dto;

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
public class EpicResponseDTO {

    private Long id;
    private String titre;
    private String description;
    private Long productBacklogId;
    private int nombreUserStories;
}
