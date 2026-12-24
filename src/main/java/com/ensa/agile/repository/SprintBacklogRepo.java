package com.ensa.agile.repository;

import com.ensa.agile.entity.SprintBacklog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SprintBacklogRepo extends JpaRepository<SprintBacklog, Long> {

    List<SprintBacklog> findByProjectIdOrderByDateDebutAsc(Long projectId);

    Optional<SprintBacklog> findFirstByProjectIdAndActifTrue(Long projectId);

    List<SprintBacklog> findByProjectIdAndActifTrue(Long projectId);
}