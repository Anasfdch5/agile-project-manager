package com.ensa.agile.repository;

import com.ensa.agile.entity.Project;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    List<Project> findByMembresUserId(Long userId);

    List<Project> findByNomContainingIgnoreCase(String nom);

    @Query("""
            select p
            from Project p
            join p.membres m
            where m.user.id = :userId
              and (
                    :nom is null
                    or lower(p.nom) like lower(concat('%', :nom, '%'))
                  )
            """)
    Page<Project> searchByMemberUserIdAndNom(
            @Param("userId") Long userId,
            @Param("nom") String nom,
            Pageable pageable
    );
}