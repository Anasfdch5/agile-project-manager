package com.ensa.agile.repository;

import com.ensa.agile.entity.Task;
import com.ensa.agile.enums.WorkItemStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskRepo extends JpaRepository<Task, Long> {

    List<Task> findByUserStoryId(Long userStoryId);

    Page<Task> findByUserStoryId(Long userStoryId, Pageable pageable);

    long countByAssigneeIdAndStatut(
            Long assigneeId,
            WorkItemStatus statut
    );

    long countByUserStoryIdAndStatut(
            Long userStoryId,
            WorkItemStatus statut
    );

    long countByUserStoryId(Long userStoryId);
}