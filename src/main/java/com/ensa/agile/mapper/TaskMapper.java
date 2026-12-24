package com.ensa.agile.mapper;

import com.ensa.agile.dto.TaskRequestDTO;
import com.ensa.agile.dto.TaskResponseDTO;
import com.ensa.agile.entity.Task;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

@Mapper(componentModel = "spring")
public interface TaskMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "userStory", ignore = true)
    @Mapping(target = "assignee", ignore = true)
    Task toEntity(TaskRequestDTO dto);

    @Mapping(source = "userStory.id", target = "userStoryId")
    @Mapping(source = "assignee.id", target = "assigneeId")
    @Mapping(source = "assignee.nomUtilisateur", target = "assigneeNomUtilisateur")
    TaskResponseDTO toResponseDTO(Task task);

    List<TaskResponseDTO> toResponseDTOList(List<Task> tasks);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "userStory", ignore = true)
    @Mapping(target = "assignee", ignore = true)
    void updateEntityFromDTO(TaskRequestDTO dto, @MappingTarget Task task);
}
