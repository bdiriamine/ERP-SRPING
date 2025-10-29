package com.segular.config;


import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Configuration
@ConfigurationProperties(prefix = "jwt")
@Validated
public class JwtConfig {

    @NotBlank(message = "JWT secret key is required")
    @Size(min = 32, message = "JWT secret should be at least 32 characters long for security")
    private String secret;

    @Positive(message = "JWT expiration must be a positive number")
    private long expiration = 86400000; // Default: 24 hours

    @Positive(message = "Refresh token expiration must be a positive number")
    private long refreshExpiration = 604800000; // 7 days

    private String issuer = "SegularApp";

    private String header = "Authorization";

    private String prefix = "Bearer ";

    private String tokenType = "JWT";

    // Security settings
    private boolean allowMultipleDevices = false;
    private int maxDevicesPerUser = 5;

    // Token claims configuration
    private String authoritiesClaim = "authorities";
    private String deviceIdClaim = "deviceId";

    // Helper methods
    public long getExpirationInSeconds() {
        return expiration / 1000;
    }

    public long getRefreshExpirationInSeconds() {
        return refreshExpiration / 1000;
    }

    public boolean isBearerToken(String authHeader) {
        return authHeader != null && authHeader.startsWith(prefix);
    }

    public String extractToken(String authHeader) {
        if (isBearerToken(authHeader)) {
            return authHeader.substring(prefix.length());
        }
        return null;
    }
}
