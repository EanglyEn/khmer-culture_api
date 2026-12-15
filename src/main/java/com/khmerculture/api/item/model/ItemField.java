package com.khmerculture.api.item.model;

import com.fasterxml.jackson.databind.JsonNode;

/** The fields of an item's JSON that the API reads itself; everything else is stored as given. */
public enum ItemField {
    ID("id"),
    TITLE("title"),
    KHMER_TITLE("khmerTitle"),
    CATEGORY("category"),
    FEATURED("isFeatured");

    private final String key;

    ItemField(String key) {
        this.key = key;
    }

    /** The name in the JSON, e.g. {@code khmerTitle}. */
    public String key() {
        return key;
    }

    /** This field of {@code item} as text, or null when it is missing. */
    public String textOf(JsonNode item) {
        JsonNode value = item.get(key);
        return value == null || value.isNull() ? null : value.asText();
    }

    /** This field of {@code item} as true or false; false when it is missing. */
    public boolean booleanOf(JsonNode item) {
        return item.path(key).asBoolean(false);
    }
}
