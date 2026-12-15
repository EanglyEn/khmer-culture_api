package com.khmerculture.api.item.model;

/** Filters for listing items; null means "any". */
public record ItemSearch(String query, ItemCategory category, Boolean featured) {

    public ItemSearch {
        query = query == null || query.isBlank() ? null : query.trim();
    }
}
