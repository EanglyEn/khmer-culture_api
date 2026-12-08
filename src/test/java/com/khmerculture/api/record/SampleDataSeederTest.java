package com.khmerculture.api.record;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Validator;
import java.nio.file.Path;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

@SpringBootTest
class SampleDataSeederTest {

    @TempDir
    static Path tempDir;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () -> "jdbc:sqlite:" + tempDir.resolve("seed.db"));
        registry.add("app.seed-sample-data", () -> "true");
    }

    @Autowired
    RecordRepository repository;

    @Autowired
    SampleDataSeeder seeder;

    @Autowired
    ObjectMapper objectMapper;

    @Autowired
    Validator validator;

    @Test
    void seedsEmptyDatabaseOnceWithValidRecordsInEveryCategory() throws Exception {
        List<RecordRequest> samples = SampleDataSeeder.loadSamples(objectMapper);
        assertThat(repository.count()).isEqualTo(samples.size());

        for (RecordRequest sample : samples) {
            assertThat(validator.validate(sample)).as(sample.title()).isEmpty();
        }

        Set<Category> categories = samples.stream().map(RecordRequest::category).collect(Collectors.toSet());
        assertThat(categories).isEqualTo(EnumSet.allOf(Category.class));

        // A second run must not add duplicates.
        seeder.run(null);
        assertThat(repository.count()).isEqualTo(samples.size());
    }
}
