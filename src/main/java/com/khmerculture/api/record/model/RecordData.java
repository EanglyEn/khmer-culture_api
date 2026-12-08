package com.khmerculture.api.record.model;

import java.util.List;

/** The editable fields of a record, already cleaned up and ready to save. */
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
