package com.ensa.agile.security;

import com.ensa.agile.entity.ProjectMember;
import com.ensa.agile.entity.User;
import com.ensa.agile.enums.Role;
import com.ensa.agile.repository.ProjectMemberRepo;
import com.ensa.agile.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;

@Service
@Transactional(readOnly = true)
public class ProjectAccessService {

    private final ProjectMemberRepo projectMemberRepo;
    private final UserRepository userRepository;

    public ProjectAccessService(ProjectMemberRepo projectMemberRepo,
                                UserRepository userRepository) {
        this.projectMemberRepo = projectMemberRepo;
        this.userRepository = userRepository;
    }

    public User getAuthenticatedUser() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String email = authentication == null
                ? null
                : authentication.getName();

        if (authentication == null
                || !authentication.isAuthenticated()
                || email == null
                || email.isBlank()
                || "anonymousUser".equals(email)) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Utilisateur non authentifié"
            );
        }

        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Utilisateur non authentifié"
                ));
    }

    public ProjectMember requireMember(Long projectId) {
        User currentUser = getAuthenticatedUser();

        return projectMemberRepo
                .findByUserIdAndProjectId(currentUser.getId(), projectId)
                .orElseThrow(() -> new AccessDeniedException(
                        "Vous n'êtes pas membre du projet " + projectId
                ));
    }

    public ProjectMember requireAnyRole(Long projectId,
                                        Role... allowedRoles) {
        ProjectMember member = requireMember(projectId);

        boolean authorized =
                Arrays.asList(allowedRoles).contains(member.getRole());

        if (!authorized) {
            throw new AccessDeniedException(
                    "Rôle insuffisant pour cette action sur le projet "
                            + projectId
            );
        }

        return member;
    }
}