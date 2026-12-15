package com.khmerculture.api.item.model;

/** A category with its names in English and Khmer and how many items it has. */
public record CategorySummary(String key, String displayName, String khmerName, String description, long count) {

    public static CategorySummary of(ItemCategory category, long count) {
        return new CategorySummary(
                category.name(), category.displayName(), category.khmerName(), category.description(), count);
    }
}
