package com.ensa.agile.service;

import com.ensa.agile.dto.PageResponseDTO;
import com.ensa.agile.dto.TaskRequestDTO;
import com.ensa.agile.dto.TaskResponseDTO;
import com.ensa.agile.enums.WorkItemStatus;
import org.springframework.data.domain.Pageable;

public interface TaskService {

    TaskResponseDTO createTask(Long storyId, TaskRequestDTO request);

    PageResponseDTO<TaskResponseDTO> getTasksByUserStory(
            Long storyId,
            Pageable pageable
    );

    TaskResponseDTO getTaskById(Long taskId);

    TaskResponseDTO updateTask(Long taskId, TaskRequestDTO request);

    TaskResponseDTO updateTaskStatus(Long taskId, WorkItemStatus statut);

    TaskResponseDTO autoAssignDeveloper(Long taskId, String requiredSkill);

    void deleteTask(Long taskId);
}