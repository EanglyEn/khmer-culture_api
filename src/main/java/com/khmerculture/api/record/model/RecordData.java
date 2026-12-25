package com.khmerculture.api.record.model;

import java.util.List;

public record RecordData(
        String title,
        Category category,
        String description,
        String province,
        List<String> tags) {

    public RecordData {
        tags = tags == null ? List.of() : List.copyOf(tags);
    }
}
