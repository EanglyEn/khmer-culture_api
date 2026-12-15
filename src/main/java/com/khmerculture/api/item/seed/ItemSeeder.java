package com.khmerculture.api.item.seed;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.khmerculture.api.item.service.ItemService;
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
 * Adds the apps' cultural items from {@value #ITEMS_FILE} on startup when the items table is
 * empty. The file is a copy of {@code assets/data/items.json} from the Flutter app. Turned off,
 * like the sample records, with {@code SEED_SAMPLE_DATA=false}.
 */
@Component
@ConditionalOnProperty(name = "app.seed-sample-data", havingValue = "true", matchIfMissing = true)
public class ItemSeeder implements ApplicationRunner {

    static final String ITEMS_FILE = "culture-items.json";

    private static final Logger log = LoggerFactory.getLogger(ItemSeeder.class);

    private final ItemService itemService;
    private final ObjectMapper objectMapper;

    public ItemSeeder(ItemService itemService, ObjectMapper objectMapper) {
        this.itemService = itemService;
        this.objectMapper = objectMapper;
    }

    @Override
    public void run(ApplicationArguments args) throws IOException {
        if (!itemService.isEmpty()) {
            return;
        }
        List<JsonNode> items = loadItems();
        itemService.addAll(items);
        log.info("Items table was empty; added {} cultural items", items.size());
    }

    List<JsonNode> loadItems() throws IOException {
        try (InputStream in = new ClassPathResource(ITEMS_FILE).getInputStream()) {
            return objectMapper.readValue(in, new TypeReference<>() { });
        }
    }
}
