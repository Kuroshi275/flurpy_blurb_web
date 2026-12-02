package com.flurpyblurb.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/** Налаштування застосунку з application.properties (префікс app.*). */
@ConfigurationProperties(prefix = "app")
public record AppProperties(
        Jwt jwt,
        Admin admin,
        boolean seedDemo,
        String frontendUrl,
        Cors cors,
        Anticheat anticheat
) {
    public record Jwt(String secret, long ttlHours) {
    }

    public record Admin(String username, String password) {
    }

    public record Cors(List<String> allowedOrigins) {
    }

    public record Anticheat(boolean enabled, double maxPointsPerSecond, long toleranceMs) {
    }
}
