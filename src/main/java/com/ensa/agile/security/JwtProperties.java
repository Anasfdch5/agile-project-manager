package com.ensa.agile.security;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "app.jwt")
@Validated
public record JwtProperties(

        @NotBlank(message = "app.jwt.secret doit être configuré")
        String secret,

        @Positive(message = "app.jwt.expiration-ms doit être positif")
        @DefaultValue("86400000")
        long expirationMs
) {
}