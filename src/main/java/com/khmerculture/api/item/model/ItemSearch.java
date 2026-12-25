package com.khmerculture.api.item.model;
public record ItemSearch(String query, ItemCategory category, Boolean featured) {

    public ItemSearch {
        query = query == null || query.isBlank() ? null : query.trim();
    }
}
