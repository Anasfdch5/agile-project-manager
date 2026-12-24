package com.ensa.agile.dto;

import com.ensa.agile.enums.Role;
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
public class ProjectMemberResponseDTO {

    private Long id;
    private Long projectId;
    private Long userId;
    private String nomUtilisateur;
    private String email;
    private Role role;
}
