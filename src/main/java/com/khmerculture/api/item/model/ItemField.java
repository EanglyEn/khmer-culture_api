package com.khmerculture.api.item.model;

import tools.jackson.databind.JsonNode;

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

    public String key() {
        return key;
    }

    public String textOf(JsonNode item) {
        JsonNode value = item.get(key);
        return value == null || value.isNull() ? null : value.asText();
    }

    public boolean booleanOf(JsonNode item) {
        return item.path(key).asBoolean(false);
    }
}
