package com.ensa.agile.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Date;
import java.util.function.Function;

@Service
public class JwtService {

    private static final Logger log =
            LoggerFactory.getLogger(JwtService.class);

    private static final int MIN_SECRET_BYTES = 32;

    private final JwtProperties jwtProperties;

    private SecretKey signingKey;

    public JwtService(JwtProperties jwtProperties) {
        this.jwtProperties = jwtProperties;
    }

    @PostConstruct
    private void init() {
        String secret = jwtProperties.secret();

        if (secret == null || secret.isBlank()) {
            throw new IllegalStateException(
                    "JWT secret is not configured (app.jwt.secret)"
            );
        }

        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);

        try {
            if (keyBytes.length < MIN_SECRET_BYTES) {
                throw new IllegalStateException(
                        "app.jwt.secret doit contenir au moins "
                                + MIN_SECRET_BYTES
                                + " octets pour HS256"
                );
            }

            this.signingKey = Keys.hmacShaKeyFor(keyBytes);
        } finally {
            Arrays.fill(keyBytes, (byte) 0);
        }

        log.info(
                "JwtService initialisé (expiration={} ms)",
                jwtProperties.expirationMs()
        );
    }

    @PreDestroy
    private void destroy() {
        this.signingKey = null;
        log.info("JwtService arrêté");
    }

    public String generateToken(String email) {
        Date now = new Date();
        Date expiration = new Date(
                now.getTime() + jwtProperties.expirationMs()
        );

        return Jwts.builder()
                .subject(email)
                .issuedAt(now)
                .expiration(expiration)
                .signWith(requireSigningKey())
                .compact();
    }

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        String email = extractUsername(token);

        return email != null
                && email.equals(userDetails.getUsername())
                && !isTokenExpired(token);
    }

    public long getExpirationMs() {
        return jwtProperties.expirationMs();
    }

    private boolean isTokenExpired(String token) {
        Date expiration = extractClaim(token, Claims::getExpiration);
        return expiration == null || expiration.before(new Date());
    }

    private <T> T extractClaim(
            String token,
            Function<Claims, T> claimsResolver) {

        Claims claims = Jwts.parser()
                .verifyWith(requireSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();

        return claimsResolver.apply(claims);
    }

    private SecretKey requireSigningKey() {
        if (signingKey == null) {
            throw new IllegalStateException(
                    "JwtService non initialisé ou déjà détruit"
            );
        }

        return signingKey;
    }
}