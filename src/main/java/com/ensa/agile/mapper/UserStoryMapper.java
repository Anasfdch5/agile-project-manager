package com.ensa.agile.mapper;

import com.ensa.agile.dto.UserStoryRequestDTO;
import com.ensa.agile.dto.UserStoryResponseDTO;
import com.ensa.agile.entity.UserStory;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UserStoryMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "scoreWSJF", ignore = true)
    @Mapping(target = "productBacklog", ignore = true)
    @Mapping(target = "epic", ignore = true)
    @Mapping(target = "sprintBacklog", ignore = true)
    @Mapping(target = "taches", ignore = true)
    UserStory toEntity(UserStoryRequestDTO dto);

    @Mapping(source = "productBacklog.id", target = "productBacklogId")
    @Mapping(source = "epic.id", target = "epicId")
    @Mapping(source = "sprintBacklog.id", target = "sprintBacklogId")
    @Mapping(expression = "java(story.getTaches() != null ? story.getTaches().size() : 0)", target = "nombreTaches")
    UserStoryResponseDTO toResponseDTO(UserStory story);

    List<UserStoryResponseDTO> toResponseDTOList(List<UserStory> stories);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "scoreWSJF", ignore = true)
    @Mapping(target = "productBacklog", ignore = true)
    @Mapping(target = "epic", ignore = true)
    @Mapping(target = "sprintBacklog", ignore = true)
    @Mapping(target = "taches", ignore = true)
    void updateEntityFromDTO(UserStoryRequestDTO dto, @MappingTarget UserStory story);
}
