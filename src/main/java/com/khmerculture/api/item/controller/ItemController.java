package com.khmerculture.api.item.controller;

import tools.jackson.databind.JsonNode;
import com.khmerculture.api.item.model.CategorySummary;
import com.khmerculture.api.item.model.ItemCategory;
import com.khmerculture.api.item.model.ItemSearch;
import com.khmerculture.api.item.service.ItemService;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/v1/items")
public class ItemController {

    private final ItemService itemService;

    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    @GetMapping
    public List<JsonNode> list(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) ItemCategory category,
            @RequestParam(required = false) Boolean featured) {
        return itemService.search(new ItemSearch(q, category, featured));
    }

    @GetMapping("/categories")
    public List<CategorySummary> categories() {
        return itemService.categories();
    }

    @GetMapping("/{id}")
    public JsonNode get(@PathVariable String id) {
        return itemService.get(id);
    }

    @PostMapping
    public ResponseEntity<JsonNode> create(@RequestBody JsonNode item) {
        JsonNode created = itemService.create(item);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.get("id").asString())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public JsonNode replace(@PathVariable String id, @RequestBody JsonNode item) {
        return itemService.replace(id, item);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        itemService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
