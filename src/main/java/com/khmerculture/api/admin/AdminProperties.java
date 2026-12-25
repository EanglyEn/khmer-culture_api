package com.khmerculture.api.admin;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties(prefix = "app.admin")
public record AdminProperties(
        String apiKey,
        String email,
        String password,
        @DefaultValue("12h") Duration sessionTtl) {

    public AdminProperties {
        apiKey = blankToNull(apiKey);
        email = blankToNull(email);
        password = blankToNull(password);
    }

    public boolean isConfigured() {
        return apiKey != null;
    }

    public boolean hasBootstrapAccount() {
        return email != null && password != null;
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
