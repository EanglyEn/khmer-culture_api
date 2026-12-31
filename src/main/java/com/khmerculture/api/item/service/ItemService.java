package com.khmerculture.api.item.service;

import com.khmerculture.api.common.ConflictException;
import com.khmerculture.api.common.NotFoundException;
import com.khmerculture.api.common.ValidationException;
import com.khmerculture.api.item.model.CategorySummary;
import com.khmerculture.api.item.model.ItemCategory;
import com.khmerculture.api.item.model.ItemField;
import com.khmerculture.api.item.model.ItemSearch;
import com.khmerculture.api.item.repository.ItemRepository;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.ObjectNode;

@Service
@Transactional
public class ItemService {

    private static final String RESOURCE = "Item";

    private final ItemRepository repository;
    private final ItemValidator validator;

    public ItemService(ItemRepository repository, ItemValidator validator) {
        this.repository = repository;
        this.validator = validator;
    }

    public List<JsonNode> search(ItemSearch search) {
        return repository.search(search);
    }

    public JsonNode get(String id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException(RESOURCE, id));
    }

    public List<CategorySummary> categories() {
        Map<String, Long> counts = repository.countByCategory();
        return Arrays.stream(ItemCategory.values())
                .map(category -> CategorySummary.of(category, counts.getOrDefault(category.name(), 0L)))
                .toList();
    }

    public JsonNode create(JsonNode item) {
        ObjectNode valid = checked(item);
        String id = ItemField.ID.textOf(valid);
        if (repository.exists(id)) {
            throw new ConflictException("Item " + id + " already exists");
        }
        try {
            repository.insert(valid);
        } catch (DuplicateKeyException e) {
            throw new ConflictException("Item " + id + " already exists");
        }
        return get(id);
    }

    public JsonNode replace(String id, JsonNode item) {
        String bodyId = item != null && item.isObject() ? ItemField.ID.textOf(item) : null;
        if (bodyId != null && !bodyId.equalsIgnoreCase(id)) {
            throw new ValidationException(List.of("id: must match the address (" + id + "); create a new item to change it"));
        }
        JsonNode existing = get(id);
        ObjectNode withId = item != null && item.isObject() ? ((ObjectNode) item).deepCopy() : null;
        if (withId != null) {
            withId.put(ItemField.ID.key(), ItemField.ID.textOf(existing));
        }
        ObjectNode valid = checked(withId);
        repository.update(valid);
        return get(id);
    }

    public void delete(String id) {
        if (!repository.deleteById(id)) {
            throw new NotFoundException(RESOURCE, id);
        }
    }

    public void addAll(List<JsonNode> items) {
        for (JsonNode item : items) {
            List<String> problems = validator.problems(item);
            if (!problems.isEmpty()) {
                throw new IllegalStateException("Item " + ItemField.ID.textOf(item) + " is not valid: " + problems);
            }
            repository.insert(normalized((ObjectNode) item));
        }
    }

    public long count() {
        return repository.countAll();
    }

    public boolean isEmpty() {
        return repository.countAll() == 0;
    }

    private ObjectNode checked(JsonNode item) {
        List<String> problems = validator.problems(item);
        if (!problems.isEmpty()) {
            throw new ValidationException(problems);
        }
        return normalized(((ObjectNode) item).deepCopy());
    }

    private static ObjectNode normalized(ObjectNode item) {
        ItemCategory.find(ItemField.CATEGORY.textOf(item))
                .ifPresent(category -> item.put(ItemField.CATEGORY.key(), category.name()));
        return item;
    }
}
