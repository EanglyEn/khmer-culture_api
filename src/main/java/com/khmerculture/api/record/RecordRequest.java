package com.khmerculture.api.record;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public record RecordRequest(
        @NotBlank @Size(max = 200) String title,
        @NotNull Category category,
        @Size(max = 10_000) String description,
        @Size(max = 100) String province,
        @Size(max = 50) List<@NotBlank @Size(max = 50) String> tags) {

    public List<String> tagsOrEmpty() {
        return tags == null ? List.of() : tags.stream().map(String::trim).distinct().toList();
    }
}
