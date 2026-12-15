package com.khmerculture.api.item.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.khmerculture.api.item.model.CategorySummary;
import com.khmerculture.api.item.model.ItemCategory;
import com.khmerculture.api.item.model.ItemSearch;
import com.khmerculture.api.item.service.ItemService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * The cultural items the Android and Flutter apps show, in the same JSON shape as the apps'
 * built-in data, so either app can use the response as is.
 */
@RestController
@RequestMapping("/api/v1/items")
public class ItemController {

    private final ItemService itemService;

    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    /** All items in the apps' order, optionally filtered. Not paged: the apps load the whole list. */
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
}
