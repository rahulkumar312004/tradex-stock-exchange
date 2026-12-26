package com.tradex.auth.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "tradex.jwt")
public record JwtProperties(
        String secret,
        String issuer,
        long expirationMinutes
) {
}
