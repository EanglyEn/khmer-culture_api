package com.khmerculture.api.record.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import java.util.Arrays;
import java.util.Locale;
import java.util.stream.Collectors;

public enum Category {
    FESTIVAL,
    FOOD,
    CRAFT,
    DANCE,
    MUSIC,
    SITE,
    CUSTOM,
    OTHER;

    @JsonValue
    public String value() {
        return name().toLowerCase(Locale.ROOT);
    }

    @JsonCreator
    public static Category fromValue(String value) {
        if (value != null) {
            for (Category category : values()) {
                if (category.value().equalsIgnoreCase(value.trim())) {
                    return category;
                }
            }
        }
        throw new IllegalArgumentException("Unknown category '" + value + "'. Allowed: " + allowedValues());
    }

    public static String allowedValues() {
        return Arrays.stream(values()).map(Category::value).collect(Collectors.joining(", "));
    }

    @Override
    public String toString() {
        return value();
    }
}
