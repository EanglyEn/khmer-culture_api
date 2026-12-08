package com.khmerculture.api.record.seed;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.khmerculture.api.record.dto.RecordRequest;
import com.khmerculture.api.record.service.RecordService;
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

/**
 * Adds the records from {@value #SAMPLE_FILE} on startup when the database is empty.
 * Turn it off with {@code SEED_SAMPLE_DATA=false}.
 */
@Component
@ConditionalOnProperty(name = "app.seed-sample-data", havingValue = "true", matchIfMissing = true)
public class SampleDataSeeder implements ApplicationRunner {

    static final String SAMPLE_FILE = "sample-records.json";

    private static final Logger log = LoggerFactory.getLogger(SampleDataSeeder.class);

    private final RecordService recordService;
    private final ObjectMapper objectMapper;

    public SampleDataSeeder(RecordService recordService, ObjectMapper objectMapper) {
        this.recordService = recordService;
        this.objectMapper = objectMapper;
    }

    @Override
    public void run(ApplicationArguments args) throws IOException {
        if (!recordService.isEmpty()) {
            return;
        }
        List<RecordRequest> samples = loadSamples();
        samples.forEach(recordService::create);
        log.info("Database was empty; added {} sample records", samples.size());
    }

    List<RecordRequest> loadSamples() throws IOException {
        try (InputStream in = new ClassPathResource(SAMPLE_FILE).getInputStream()) {
            return objectMapper.readValue(in, new TypeReference<>() { });
        }
    }
}
