package com.khmerculture.api.record.model;

import java.time.Instant;
import java.util.List;

/** A stored cultural heritage record. */
public record CultureRecord(
        long id,
        String title,
        Category category,
        String description,
        String province,
        List<String> tags,
        Instant createdAt,
        Instant updatedAt) {
}
