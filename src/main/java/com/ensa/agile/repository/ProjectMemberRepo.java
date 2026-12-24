package com.ensa.agile.repository;

import com.ensa.agile.entity.ProjectMember;
import com.ensa.agile.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProjectMemberRepo
        extends JpaRepository<ProjectMember, Long> {

    Optional<ProjectMember> findByUserIdAndProjectId(
            Long userId,
            Long projectId
    );

    List<ProjectMember> findByProjectId(Long projectId);

    long countByProjectIdAndRole(Long projectId, Role role);
}