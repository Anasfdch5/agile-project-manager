package com.ensa.agile.service.impl;

import com.ensa.agile.dto.PageResponseDTO;
import com.ensa.agile.dto.ProjectRequestDTO;
import com.ensa.agile.dto.ProjectResponseDTO;
import com.ensa.agile.entity.ProductBacklog;
import com.ensa.agile.entity.Project;
import com.ensa.agile.entity.ProjectMember;
import com.ensa.agile.entity.User;
import com.ensa.agile.enums.Role;
import com.ensa.agile.exception.ResourceNotFoundException;
import com.ensa.agile.mapper.ProjectMapper;
import com.ensa.agile.repository.ProjectMemberRepo;
import com.ensa.agile.repository.ProjectRepository;
import com.ensa.agile.security.ProjectAccessService;
import com.ensa.agile.service.ProjectService;
import com.ensa.agile.util.PaginationUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
@Transactional
public class ProjectServiceImpl implements ProjectService {

    private static final Set<String> ALLOWED_SORT_PROPERTIES =
            Set.of("id", "nom");

    private final ProjectRepository projectRepository;
    private final ProjectMemberRepo projectMemberRepo;
    private final ProjectAccessService projectAccessService;
    private final ProjectMapper projectMapper;

    public ProjectServiceImpl(ProjectRepository projectRepository,
                              ProjectMemberRepo projectMemberRepo,
                              ProjectAccessService projectAccessService,
                              ProjectMapper projectMapper) {
        this.projectRepository = projectRepository;
        this.projectMemberRepo = projectMemberRepo;
        this.projectAccessService = projectAccessService;
        this.projectMapper = projectMapper;
    }

    @Override
    public ProjectResponseDTO createProject(ProjectRequestDTO request) {
        User creator = projectAccessService.getAuthenticatedUser();

        Project project = projectMapper.toEntity(request);

        ProductBacklog backlog = new ProductBacklog();
        backlog.setNom(request.getNom());
        backlog.setDescription("Product Backlog du projet " + request.getNom());
        backlog.setProject(project);
        project.setProductBacklog(backlog);

        Project saved = projectRepository.save(project);

        ProjectMember owner = new ProjectMember();
        owner.setProject(saved);
        owner.setUser(creator);
        owner.setRole(Role.PRODUCT_OWNER);
        projectMemberRepo.save(owner);
        saved.getMembres().add(owner);

        return projectMapper.toResponseDTO(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<ProjectResponseDTO> getProjects(
            String nom,
            Pageable pageable) {

        User currentUser = projectAccessService.getAuthenticatedUser();

        Pageable safePageable = PaginationUtils.validate(
                pageable,
                ALLOWED_SORT_PROPERTIES
        );

        String normalizedNom = nom == null || nom.isBlank()
                ? null
                : nom.trim();

        Page<Project> projects =
                projectRepository.searchByMemberUserIdAndNom(
                        currentUser.getId(),
                        normalizedNom,
                        safePageable
                );

        return PageResponseDTO.from(
                projects.map(projectMapper::toResponseDTO)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponseDTO getProjectById(Long id) {
        projectAccessService.requireMember(id);
        return projectMapper.toResponseDTO(findProjectById(id));
    }

    @Override
    public ProjectResponseDTO updateProject(Long id, ProjectRequestDTO request) {
        projectAccessService.requireAnyRole(id, Role.PRODUCT_OWNER);
        Project project = findProjectById(id);
        projectMapper.updateEntityFromDTO(request, project);
        return projectMapper.toResponseDTO(projectRepository.save(project));
    }

    @Override
    public void deleteProject(Long id) {
        projectAccessService.requireAnyRole(id, Role.PRODUCT_OWNER);
        Project project = findProjectById(id);
        projectRepository.delete(project);
    }

    private Project findProjectById(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Projet introuvable avec l'id : " + id));
    }
}