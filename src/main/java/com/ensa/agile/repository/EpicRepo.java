package com.ensa.agile.repository;

import com.ensa.agile.entity.Epic;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EpicRepo extends JpaRepository<Epic, Long> {

    List<Epic> findByProductBacklogId(Long productBacklogId);

    List<Epic> findByProductBacklogProjectId(Long projectId);
}