package com.khmerculture.api.record.seed;

import static org.assertj.core.api.Assertions.assertThat;

import com.khmerculture.api.record.dto.RecordRequest;
import com.khmerculture.api.record.model.Category;
import com.khmerculture.api.record.repository.RecordRepository;
import com.khmerculture.api.support.IntegrationTest;
import jakarta.validation.Validator;
import java.nio.file.Path;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** Uses its own database with seeding turned on, so it does not extend {@link IntegrationTest}. */
@SpringBootTest
class SampleDataSeederTest {

    private static final Path DATABASE = IntegrationTest.newTempDatabase();

    @DynamicPropertySource
    static void seededDatabase(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () -> "jdbc:sqlite:" + DATABASE);
        registry.add("app.seed-sample-data", () -> "true");
    }

    @Autowired
    SampleDataSeeder seeder;

    @Autowired
    RecordRepository repository;

    @Autowired
    Validator validator;

    @Test
    void seedsEmptyDatabaseOnStartup() throws Exception {
        assertThat(repository.countAll()).isEqualTo(seeder.loadSamples().size());
    }

    @Test
    void doesNotAddDuplicatesWhenRunAgain() throws Exception {
        long before = repository.countAll();
        seeder.run(null);
        assertThat(repository.countAll()).isEqualTo(before);
    }

    @Test
    void samplesAreValidAndCoverEveryCategory() throws Exception {
        List<RecordRequest> samples = seeder.loadSamples();

        samples.forEach(sample -> assertThat(validator.validate(sample)).as(sample.title()).isEmpty());

        Set<Category> categories = samples.stream().map(RecordRequest::category).collect(Collectors.toSet());
        assertThat(categories).isEqualTo(EnumSet.allOf(Category.class));
    }
}
