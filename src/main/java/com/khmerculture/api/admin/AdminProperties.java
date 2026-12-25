package com.khmerculture.api.admin;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.admin")
public record AdminProperties(String apiKey) {

    public AdminProperties {
        apiKey = apiKey == null || apiKey.isBlank() ? null : apiKey.trim();
    }

    public boolean isConfigured() {
        return apiKey != null;
    }
}
