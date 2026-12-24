package com.ensa.agile.mapper;

import com.ensa.agile.dto.ProjectRequestDTO;
import com.ensa.agile.dto.ProjectResponseDTO;
import com.ensa.agile.entity.Project;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ProjectMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "membres", ignore = true)
    @Mapping(target = "productBacklog", ignore = true)
    @Mapping(target = "sprintBacklogs", ignore = true)
    Project toEntity(ProjectRequestDTO dto);

    @Mapping(source = "productBacklog.id", target = "productBacklogId")
    @Mapping(expression = "java(project.getMembres() != null ? project.getMembres().size() : 0)", target = "nombreMembres")
    @Mapping(expression = "java(project.getSprintBacklogs() != null ? project.getSprintBacklogs().size() : 0)", target = "nombreSprints")
    ProjectResponseDTO toResponseDTO(Project project);

    List<ProjectResponseDTO> toResponseDTOList(List<Project> projects);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "membres", ignore = true)
    @Mapping(target = "productBacklog", ignore = true)
    @Mapping(target = "sprintBacklogs", ignore = true)
    void updateEntityFromDTO(ProjectRequestDTO dto, @MappingTarget Project project);
}
