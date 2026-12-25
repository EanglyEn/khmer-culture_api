package com.khmerculture.api.item.model;

public record CategorySummary(String key, String displayName, String khmerName, String description, long count) {

    public static CategorySummary of(ItemCategory category, long count) {
        return new CategorySummary(
                category.name(), category.displayName(), category.khmerName(), category.description(), count);
    }
}
