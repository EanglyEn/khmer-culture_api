package com.khmerculture.api.record;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

/** Loads sample-records.json into the database on startup, but only when it has no records yet. */
@Component
@ConditionalOnProperty(name = "app.seed-sample-data", havingValue = "true", matchIfMissing = true)
public class SampleDataSeeder implements ApplicationRunner {

    static final String SAMPLE_FILE = "sample-records.json";

    private static final Logger log = LoggerFactory.getLogger(SampleDataSeeder.class);

    private final RecordRepository repository;
    private final ObjectMapper objectMapper;

    public SampleDataSeeder(RecordRepository repository, ObjectMapper objectMapper) {
        this.repository = repository;
        this.objectMapper = objectMapper;
    }

    @Override
    public void run(ApplicationArguments args) throws IOException {
        if (repository.count() > 0) {
            return;
        }
        List<RecordRequest> samples = loadSamples(objectMapper);
        samples.forEach(repository::insert);
        log.info("Database was empty; added {} sample records", samples.size());
    }

    static List<RecordRequest> loadSamples(ObjectMapper objectMapper) throws IOException {
        try (InputStream in = new ClassPathResource(SAMPLE_FILE).getInputStream()) {
            return objectMapper.readValue(in, new TypeReference<>() { });
        }
    }
}
