package com.khmerculture.api.admin.auth;

import com.khmerculture.api.admin.AdminProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class AdminAccountSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminAccountSeeder.class);

    private final AdminProperties properties;
    private final AdminAuthService authService;

    public AdminAccountSeeder(AdminProperties properties, AdminAuthService authService) {
        this.properties = properties;
        this.authService = authService;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!properties.hasBootstrapAccount()) {
            return;
        }
        if (authService.createAccountIfMissing(properties.email(), properties.password())) {
            log.info("Created admin account {}", properties.email());
        }
    }
}
