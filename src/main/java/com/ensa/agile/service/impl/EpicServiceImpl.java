package com.ensa.agile.service.impl;

import com.ensa.agile.dto.EpicRequestDTO;
import com.ensa.agile.dto.EpicResponseDTO;
import com.ensa.agile.entity.Epic;
import com.ensa.agile.entity.ProductBacklog;
import com.ensa.agile.entity.UserStory;
import com.ensa.agile.enums.Role;
import com.ensa.agile.exception.ResourceNotFoundException;
import com.ensa.agile.mapper.EpicMapper;
import com.ensa.agile.repository.EpicRepo;
import com.ensa.agile.repository.ProductBacklogRepo;
import com.ensa.agile.security.ProjectAccessService;
import com.ensa.agile.service.EpicService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class EpicServiceImpl implements EpicService {

    private final EpicRepo epicRepo;
    private final ProductBacklogRepo productBacklogRepo;
    private final ProjectAccessService projectAccessService;
    private final EpicMapper epicMapper;

    public EpicServiceImpl(EpicRepo epicRepo,
                           ProductBacklogRepo productBacklogRepo,
                           ProjectAccessService projectAccessService,
                           EpicMapper epicMapper) {
        this.epicRepo = epicRepo;
        this.productBacklogRepo = productBacklogRepo;
        this.projectAccessService = projectAccessService;
        this.epicMapper = epicMapper;
    }

    @Override
    public EpicResponseDTO createEpic(Long projectId, EpicRequestDTO request) {
        projectAccessService.requireAnyRole(projectId, Role.PRODUCT_OWNER, Role.SCRUM_MASTER);

        ProductBacklog backlog = productBacklogRepo.findByProjectId(projectId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product Backlog introuvable pour le projet : " + projectId));

        Epic epic = epicMapper.toEntity(request);
        epic.setProductBacklog(backlog);

        return epicMapper.toResponseDTO(epicRepo.save(epic));
    }

    @Override
    @Transactional(readOnly = true)
    public List<EpicResponseDTO> getEpicsByProject(Long projectId) {
        projectAccessService.requireMember(projectId);
        return epicMapper.toResponseDTOList(epicRepo.findByProductBacklogProjectId(projectId));
    }

    @Override
    @Transactional(readOnly = true)
    public EpicResponseDTO getEpicById(Long epicId) {
        Epic epic = findEpicById(epicId);
        projectAccessService.requireMember(epic.getProductBacklog().getProject().getId());
        return epicMapper.toResponseDTO(epic);
    }

    @Override
    public EpicResponseDTO updateEpic(Long epicId, EpicRequestDTO request) {
        Epic epic = findEpicById(epicId);
        projectAccessService.requireAnyRole(
                epic.getProductBacklog().getProject().getId(),
                Role.PRODUCT_OWNER, Role.SCRUM_MASTER);

        epicMapper.updateEntityFromDTO(request, epic);
        return epicMapper.toResponseDTO(epicRepo.save(epic));
    }

    @Override
    public void deleteEpic(Long epicId) {
        Epic epic = findEpicById(epicId);
        projectAccessService.requireAnyRole(
                epic.getProductBacklog().getProject().getId(),
                Role.PRODUCT_OWNER, Role.SCRUM_MASTER);

        for (UserStory story : epic.getUserStories()) {
            story.setEpic(null);
        }
        epicRepo.delete(epic);
    }

    private Epic findEpicById(Long epicId) {
        return epicRepo.findById(epicId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Epic introuvable avec l'id : " + epicId));
    }
}
