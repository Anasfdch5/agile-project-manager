package com.ensa.agile.repository;

import com.ensa.agile.entity.UserStory;
import com.ensa.agile.enums.WorkItemStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserStoryRepo extends JpaRepository<UserStory, Long> {

    List<UserStory> findByProductBacklogIdOrderByScoreWSJFDesc(
            Long productBacklogId
    );

    List<UserStory> findByEpicId(Long epicId);

    List<UserStory> findBySprintBacklogId(Long sprintBacklogId);

    List<UserStory> findByProductBacklogIdAndStatut(
            Long productBacklogId,
            WorkItemStatus statut
    );

    long countBySprintBacklogIdAndStatut(
            Long sprintBacklogId,
            WorkItemStatus statut
    );

    long countBySprintBacklogId(Long sprintBacklogId);

    @Query("""
            select us
            from UserStory us
            where us.productBacklog.id = :backlogId
              and (:statut is null or us.statut = :statut)
              and (
                    :keyword is null
                    or lower(us.titre) like lower(concat('%', :keyword, '%'))
                    or lower(us.description) like lower(concat('%', :keyword, '%'))
                  )
            """)
    Page<UserStory> searchBacklogStories(
            @Param("backlogId") Long backlogId,
            @Param("statut") WorkItemStatus statut,
            @Param("keyword") String keyword,
            Pageable pageable
    );
}