package com.ensa.agile.service.strategy;

import com.ensa.agile.entity.ProjectMember;
import com.ensa.agile.entity.User;
import com.ensa.agile.enums.Role;
import com.ensa.agile.enums.WorkItemStatus;
import com.ensa.agile.repository.TaskRepo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.hibernate.validator.internal.util.Contracts.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CompetenceDisponibiliteChargeStrategyTest {

    @Mock
    private TaskRepo taskRepo;

    @InjectMocks
    private CompetenceDisponibiliteChargeStrategy strategy;

    @Test
    void chooseDeveloper_picksLeastLoadedAvailableDeveloperWithSkill() {
        User devBusy = developer(
                2L,
                "dev_busy",
                true,
                Set.of("Spring Boot", "Java")
        );

        User devFree = developer(
                3L,
                "dev_free",
                true,
                Set.of("spring boot")
        );

        User devUnavailable = developer(
                4L,
                "dev_off",
                false,
                Set.of("Spring Boot")
        );

        when(taskRepo.countByAssigneeIdAndStatut(
                2L,
                WorkItemStatus.IN_PROGRESS
        )).thenReturn(2L);

        when(taskRepo.countByAssigneeIdAndStatut(
                3L,
                WorkItemStatus.IN_PROGRESS
        )).thenReturn(0L);

        Optional<User> actual = strategy.chooseDeveloper(
                List.of(
                        member(devBusy),
                        member(devFree),
                        member(devUnavailable)
                ),
                "spring"
        );

        assertTrue(actual.isPresent());
        assertEquals(3L, actual.get().getId());
        assertEquals("dev_free", actual.get().getNomUtilisateur());
    }

    @Test
    void chooseDeveloper_returnsEmptyWhenNoAvailableDeveloperHasSkill() {
        User devUnavailable = developer(
                4L,
                "dev_off",
                false,
                Set.of("Spring Boot")
        );

        User devWithoutSkill = developer(
                5L,
                "dev_angular",
                true,
                Set.of("Angular")
        );

        Optional<User> actual = strategy.chooseDeveloper(
                List.of(
                        member(devUnavailable),
                        member(devWithoutSkill)
                ),
                "spring"
        );

        assertTrue(actual.isEmpty());
    }

    private User developer(
            Long id,
            String nomUtilisateur,
            boolean disponible,
            Set<String> competences) {

        User user = new User();
        user.setId(id);
        user.setNomUtilisateur(nomUtilisateur);
        user.setDisponible(disponible);
        user.setCompetences(competences);
        return user;
    }

    private ProjectMember member(User user) {
        ProjectMember member = new ProjectMember();
        member.setUser(user);
        member.setRole(Role.DEVELOPER);
        return member;
    }
}