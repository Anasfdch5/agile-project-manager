package com.ensa.agile.mapper;

import com.ensa.agile.dto.EpicRequestDTO;
import com.ensa.agile.dto.EpicResponseDTO;
import com.ensa.agile.entity.Epic;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring")
public interface EpicMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "productBacklog", ignore = true)
    @Mapping(target = "userStories", ignore = true)
    Epic toEntity(EpicRequestDTO dto);

    @Mapping(source = "productBacklog.id", target = "productBacklogId")
    @Mapping(expression = "java(epic.getUserStories() != null ? epic.getUserStories().size() : 0)", target = "nombreUserStories")
    EpicResponseDTO toResponseDTO(Epic epic);

    List<EpicResponseDTO> toResponseDTOList(List<Epic> epics);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "productBacklog", ignore = true)
    @Mapping(target = "userStories", ignore = true)
    void updateEntityFromDTO(EpicRequestDTO dto, @MappingTarget Epic epic);
}
