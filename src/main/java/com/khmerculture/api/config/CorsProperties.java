package com.khmerculture.api.config;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** Frontend origins allowed to call the API, from {@code app.cors.allowed-origins} (env: CORS_ORIGINS). */
@ConfigurationProperties(prefix = "app.cors")
public record CorsProperties(List<String> allowedOrigins) {

    public CorsProperties {
        allowedOrigins = allowedOrigins == null
                ? List.of()
                : allowedOrigins.stream().map(String::trim).filter(origin -> !origin.isEmpty()).toList();
    }
}
