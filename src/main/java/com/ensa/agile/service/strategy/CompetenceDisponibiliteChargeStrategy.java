package com.ensa.agile.service.strategy;

import com.ensa.agile.entity.ProjectMember;
import com.ensa.agile.entity.User;
import com.ensa.agile.enums.Role;
import com.ensa.agile.enums.WorkItemStatus;
import com.ensa.agile.repository.TaskRepo;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class CompetenceDisponibiliteChargeStrategy
        implements DeveloperAssignmentStrategy {

    private final TaskRepo taskRepo;

    public CompetenceDisponibiliteChargeStrategy(TaskRepo taskRepo) {
        this.taskRepo = taskRepo;
    }

    @Override
    public Optional<User> chooseDeveloper(
            List<ProjectMember> projectMembers,
            String requiredSkill) {

        if (projectMembers == null || projectMembers.isEmpty()) {
            return Optional.empty();
        }

        String normalizedSkill = requiredSkill == null
                ? ""
                : requiredSkill.trim().toLowerCase(Locale.ROOT);

        List<User> candidates = projectMembers.stream()
                .filter(Objects::nonNull)
                .filter(member -> member.getRole() == Role.DEVELOPER)
                .map(ProjectMember::getUser)
                .filter(Objects::nonNull)
                .filter(user -> user.getId() != null)
                .filter(User::isDisponible)
                .filter(user -> hasRequiredSkill(user, normalizedSkill))
                .toList();

        if (candidates.isEmpty()) {
            return Optional.empty();
        }

        Map<Long, Long> workloadByUserId = candidates.stream()
                .collect(Collectors.toMap(
                        User::getId,
                        user -> taskRepo.countByAssigneeIdAndStatut(
                                user.getId(),
                                WorkItemStatus.IN_PROGRESS
                        ),
                        (first, second) -> first
                ));

        Comparator<User> leastBusyFirst =
                Comparator.comparingLong(
                                (User user) -> workloadByUserId
                                        .getOrDefault(user.getId(), 0L)
                        )
                        .thenComparing(
                                User::getId,
                                Comparator.nullsLast(Long::compareTo)
                        );

        return candidates.stream()
                .min(leastBusyFirst);
    }

    private boolean hasRequiredSkill(User user, String normalizedSkill) {
        if (normalizedSkill.isEmpty()) {
            return true;
        }

        if (user.getCompetences() == null) {
            return false;
        }

        return user.getCompetences()
                .stream()
                .filter(Objects::nonNull)
                .map(competence -> competence
                        .trim()
                        .toLowerCase(Locale.ROOT))
                .anyMatch(competence ->
                        competence.contains(normalizedSkill));
    }
}