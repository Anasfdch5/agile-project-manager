package com.ensa.agile.service;

import com.ensa.agile.dto.PageResponseDTO;
import com.ensa.agile.dto.UserStoryRequestDTO;
import com.ensa.agile.dto.UserStoryResponseDTO;
import com.ensa.agile.enums.WorkItemStatus;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface UserStoryService {

    UserStoryResponseDTO createUserStory(
            Long projectId,
            UserStoryRequestDTO request
    );

    PageResponseDTO<UserStoryResponseDTO> getBacklogStories(
            Long projectId,
            WorkItemStatus statut,
            String keyword,
            Pageable pageable
    );

    List<UserStoryResponseDTO> getStoriesByEpic(Long epicId);

    UserStoryResponseDTO getUserStoryById(Long storyId);

    UserStoryResponseDTO updateUserStory(
            Long storyId,
            UserStoryRequestDTO request
    );

    void deleteUserStory(Long storyId);
}