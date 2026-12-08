package com.khmerculture.api.record.dto;

import com.khmerculture.api.record.model.Category;
import com.khmerculture.api.record.model.RecordData;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

/** JSON body for creating or replacing a record. */
public record RecordRequest(
        @NotBlank @Size(max = 200) String title,
        @NotNull Category category,
        @Size(max = 10_000) String description,
        @Size(max = 100) String province,
        @Size(max = 50) List<@NotBlank @Size(max = 50) String> tags) {

    /** Trims text, turns blank optional fields into null, and removes duplicate tags. */
    public RecordData toRecordData() {
        List<String> cleanTags = tags == null
                ? List.of()
                : tags.stream().map(String::trim).distinct().toList();
        return new RecordData(title.trim(), category, blankToNull(description), blankToNull(province), cleanTags);
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
