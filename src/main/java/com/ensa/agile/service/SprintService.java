package com.ensa.agile.service;

import com.ensa.agile.dto.SprintRequestDTO;
import com.ensa.agile.dto.SprintResponseDTO;
import com.ensa.agile.dto.UserStoryResponseDTO;

import java.util.List;

public interface SprintService {

    SprintResponseDTO createSprint(Long projectId, SprintRequestDTO request);

    List<SprintResponseDTO> getSprintsByProject(Long projectId);

    SprintResponseDTO getSprintById(Long sprintId);

    SprintResponseDTO activateSprint(Long sprintId);

    UserStoryResponseDTO addUserStoryToSprint(Long sprintId, Long storyId);

    void removeUserStoryFromSprint(Long sprintId, Long storyId);
}