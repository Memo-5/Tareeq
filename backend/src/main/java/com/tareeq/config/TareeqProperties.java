package com.tareeq.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/**
 * Strongly-typed configuration properties for Tareeq backend.
 */
@ConfigurationProperties(prefix = "tareeq")
public record TareeqProperties(
        Jwt jwt,
        Cors cors,
        Ai ai,
        News news
) {
    public record Jwt(String secret, long expirationMs) {}

    public record Cors(List<String> allowedOrigins) {}

    public record Ai(String provider, String apiKey, String model) {}

    public record News(boolean syncEnabled, String syncCron) {}
}
