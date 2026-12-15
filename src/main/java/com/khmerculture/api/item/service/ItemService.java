package com.khmerculture.api.item.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.khmerculture.api.common.NotFoundException;
import com.khmerculture.api.item.model.CategorySummary;
import com.khmerculture.api.item.model.ItemCategory;
import com.khmerculture.api.item.model.ItemField;
import com.khmerculture.api.item.model.ItemSearch;
import com.khmerculture.api.item.repository.ItemRepository;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Use cases for the cultural items the apps show. */
@Service
@Transactional
public class ItemService {

    private final ItemRepository repository;

    public ItemService(ItemRepository repository) {
        this.repository = repository;
    }

    public List<JsonNode> search(ItemSearch search) {
        return repository.search(search);
    }

    public JsonNode get(String id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException("Item", id));
    }

    /** Every category in the apps' order, with its item count (0 when it has none). */
    public List<CategorySummary> categories() {
        Map<String, Long> counts = repository.countByCategory();
        return Arrays.stream(ItemCategory.values())
                .map(category -> CategorySummary.of(category, counts.getOrDefault(category.name(), 0L)))
                .toList();
    }

    /**
     * Adds items in order. Each needs a text {@code id} and {@code title} and a known
     * {@code category}; anything else is kept as given.
     */
    public void addAll(List<JsonNode> items) {
        for (JsonNode item : items) {
            String id = ItemField.ID.textOf(item);
            String title = ItemField.TITLE.textOf(item);
            if (id == null || id.isBlank() || title == null || title.isBlank()) {
                throw new IllegalArgumentException("Every item needs an id and a title: " + id);
            }
            if (ItemCategory.find(ItemField.CATEGORY.textOf(item)).isEmpty()) {
                throw new IllegalArgumentException("Item " + id + " has an unknown category");
            }
            repository.insert(item);
        }
    }

    public boolean isEmpty() {
        return repository.countAll() == 0;
    }
}
