package com.ensa.agile.service.impl;

import com.ensa.agile.dto.AuthResponseDTO;
import com.ensa.agile.dto.LoginRequestDTO;
import com.ensa.agile.dto.RegisterRequestDTO;
import com.ensa.agile.dto.UserResponseDTO;
import com.ensa.agile.entity.User;
import com.ensa.agile.repository.UserRepository;
import com.ensa.agile.security.JwtService;
import com.ensa.agile.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.Locale;

@Service
@Transactional
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthServiceImpl(UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           AuthenticationManager authenticationManager,
                           JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Override
    public AuthResponseDTO register(RegisterRequestDTO request) {
        String email = normalizeEmail(request.getEmail());
        String nomUtilisateur = normalizeNomUtilisateur(
                request.getNomUtilisateur()
        );

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Un utilisateur existe déjà avec cet email"
            );
        }

        if (userRepository.existsByNomUtilisateur(nomUtilisateur)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ce nom d'utilisateur est déjà utilisé"
            );
        }

        User user = new User();
        user.setNomUtilisateur(nomUtilisateur);
        user.setEmail(email);
        user.setMotDePasse(passwordEncoder.encode(request.getMotDePasse()));

        if (request.getCompetences() == null) {
            user.setCompetences(new HashSet<>());
        } else {
            user.setCompetences(new HashSet<>(request.getCompetences()));
        }

        user.setDisponible(
                request.getDisponible() == null || request.getDisponible()
        );

        User savedUser = userRepository.save(user);
        return buildAuthResponse(savedUser);
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponseDTO login(LoginRequestDTO request) {
        String email = normalizeEmail(request.getEmail());

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            email,
                            request.getMotDePasse()
                    )
            );
        } catch (AuthenticationException exception) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Email ou mot de passe incorrect"
            );
        }

        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Email ou mot de passe incorrect"
                ));

        return buildAuthResponse(user);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponseDTO getCurrentUser() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getName())) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Utilisateur non authentifié"
            );
        }

        User user = userRepository
                .findByEmailIgnoreCase(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Utilisateur non authentifié"
                ));

        return toUserResponse(user);
    }

    private String normalizeEmail(String email) {
        if (email == null) {
            return null;
        }

        return email.trim().toLowerCase(Locale.ROOT);
    }

    private String normalizeNomUtilisateur(String nomUtilisateur) {
        if (nomUtilisateur == null) {
            return null;
        }

        return nomUtilisateur.trim();
    }

    private AuthResponseDTO buildAuthResponse(User user) {
        return AuthResponseDTO.builder()
                .token(jwtService.generateToken(user.getEmail()))
                .type("Bearer")
                .expiresIn(jwtService.getExpirationMs())
                .user(toUserResponse(user))
                .build();
    }

    private UserResponseDTO toUserResponse(User user) {
        return UserResponseDTO.builder()
                .id(user.getId())
                .nomUtilisateur(user.getNomUtilisateur())
                .email(user.getEmail())
                .competences(
                        user.getCompetences() == null
                                ? new HashSet<>()
                                : new HashSet<>(user.getCompetences())
                )
                .disponible(user.isDisponible())
                .build();
    }
}