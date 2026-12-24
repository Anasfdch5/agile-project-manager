package com.ensa.agile.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

@Getter
@Setter
@Builder
public class UserResponseDTO {

    private Long id;
    private String nomUtilisateur;
    private String email;
    private Set<String> competences;
    private boolean disponible;
}