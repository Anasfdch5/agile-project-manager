package com.ensa.agile.mapper;

import com.ensa.agile.dto.SprintRequestDTO;
import com.ensa.agile.dto.SprintResponseDTO;
import com.ensa.agile.entity.SprintBacklog;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring")
public interface SprintMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "project", ignore = true)
    @Mapping(target = "userStories", ignore = true)
    SprintBacklog toEntity(SprintRequestDTO dto);

    @Mapping(source = "project.id", target = "projectId")
    @Mapping(expression = "java(sprint.getUserStories() != null ? sprint.getUserStories().size() : 0)", target = "nombreUserStories")
    @Mapping(target = "userStoriesTerminees", ignore = true)
    SprintResponseDTO toResponseDTO(SprintBacklog sprint);

    List<SprintResponseDTO> toResponseDTOList(List<SprintBacklog> sprints);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "project", ignore = true)
    @Mapping(target = "userStories", ignore = true)
    void updateEntityFromDTO(SprintRequestDTO dto, @MappingTarget SprintBacklog sprint);
}
