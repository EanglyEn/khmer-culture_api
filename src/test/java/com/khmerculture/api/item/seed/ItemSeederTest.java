package com.khmerculture.api.item.seed;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.khmerculture.api.item.model.ItemCategory;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** Checks the bundled items file, which is copied from the Flutter app. */
class ItemSeederTest {

    private final ItemSeeder seeder = new ItemSeeder(null, new ObjectMapper());

    @Test
    void bundledItemsAreValid() throws Exception {
        List<JsonNode> items = seeder.loadItems();

        assertThat(items).hasSize(43);
        Set<String> ids = new HashSet<>();
        Set<String> categories = new HashSet<>();
        for (JsonNode item : items) {
            assertThat(ids.add(item.get("id").asText().toLowerCase())).as("unique id").isTrue();
            assertThat(item.get("title").asText()).isNotBlank();
            assertThat(item.get("details").get("type").asText()).isNotBlank();
            categories.add(ItemCategory.find(item.get("category").asText()).orElseThrow().name());
        }
        assertThat(categories).hasSize(ItemCategory.values().length);
    }
}
