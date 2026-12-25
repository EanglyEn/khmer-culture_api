package com.khmerculture.api.support;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import com.khmerculture.api.admin.auth.AdminAuthInterceptor;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.MockMvcBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

@SpringBootTest
@AutoConfigureMockMvc
@Import(IntegrationTest.AdminKeyHeader.class)
public abstract class IntegrationTest {

    public static final String ADMIN_KEY = "test-admin-key";

    private static final Path DATABASE = newTempDatabase();

    @DynamicPropertySource
    static void testDatabase(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () -> "jdbc:sqlite:" + DATABASE);
        registry.add("app.seed-sample-data", () -> "false");
        registry.add("app.admin.api-key", () -> ADMIN_KEY);
    }

    public static Path newTempDatabase() {
        try {
            Path file = Files.createTempFile("khmer-culture-test-", ".db");
            file.toFile().deleteOnExit();
            return file;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @TestConfiguration
    static class AdminKeyHeader {

        @Bean
        MockMvcBuilderCustomizer adminKeyOnEveryRequest() {
            return builder -> builder.defaultRequest(get("/").header(AdminAuthInterceptor.KEY_HEADER, ADMIN_KEY));
        }
    }
}
