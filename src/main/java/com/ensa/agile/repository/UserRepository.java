package com.ensa.agile.repository;

import com.ensa.agile.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmailIgnoreCase(String email);

    Optional<User> findByNomUtilisateur(String nomUtilisateur);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByNomUtilisateur(String nomUtilisateur);
}