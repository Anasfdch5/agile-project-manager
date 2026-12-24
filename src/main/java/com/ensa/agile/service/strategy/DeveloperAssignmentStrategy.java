package com.ensa.agile.service.strategy;

import com.ensa.agile.entity.ProjectMember;
import com.ensa.agile.entity.User;

import java.util.List;
import java.util.Optional;

public interface DeveloperAssignmentStrategy {

    /**
     * Choisit le développeur à affecter parmi les membres du projet.
     *
     * La stratégie ne vérifie pas les permissions et ne sauvegarde pas
     * la tâche : ces responsabilités restent dans TaskServiceImpl.
     *
     * @return le développeur choisi, ou Optional.empty() si aucun candidat
     *         ne correspond à la règle d'affectation
     */
    Optional<User> chooseDeveloper(
            List<ProjectMember> projectMembers,
            String requiredSkill
    );
}