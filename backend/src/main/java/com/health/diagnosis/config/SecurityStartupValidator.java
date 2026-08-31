package com.health.diagnosis.config;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

/** Fail fast when a deployment accidentally uses a missing or placeholder JWT secret. */
@Configuration
public class SecurityStartupValidator {

    @Value("${health.jwt.secret}")
    private String jwtSecret;

    @PostConstruct
    void validate() {
        String normalized = jwtSecret == null ? "" : jwtSecret.trim();
        if (normalized.length() < 32 || normalized.toLowerCase().contains("change_me")) {
            throw new IllegalStateException("JWT_SECRET must be a random value of at least 32 characters");
        }
    }
}
