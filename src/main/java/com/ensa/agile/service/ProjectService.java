package com.ensa.agile.service;

import com.ensa.agile.dto.PageResponseDTO;
import com.ensa.agile.dto.ProjectRequestDTO;
import com.ensa.agile.dto.ProjectResponseDTO;
import org.springframework.data.domain.Pageable;

public interface ProjectService {

    ProjectResponseDTO createProject(ProjectRequestDTO request);

    PageResponseDTO<ProjectResponseDTO> getProjects(
            String nom,
            Pageable pageable
    );

    ProjectResponseDTO getProjectById(Long id);

    ProjectResponseDTO updateProject(Long id, ProjectRequestDTO request);

    void deleteProject(Long id);
}