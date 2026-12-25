package com.khmerculture.api.record.model;

import java.util.List;

public record ExploreItem(
        long id,
        String title,
        Category category,
        String province,
        String summary,
        List<String> tags) {

    public static final int SUMMARY_MAX_LENGTH = 140;

    public static ExploreItem from(CultureRecord record) {
        return new ExploreItem(
                record.id(),
                record.title(),
                record.category(),
                record.province(),
                summarize(record.description()),
                record.tags());
    }

    static String summarize(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        String trimmed = text.strip();
        if (trimmed.length() <= SUMMARY_MAX_LENGTH) {
            return trimmed;
        }
        String cut = trimmed.substring(0, SUMMARY_MAX_LENGTH);
        int lastSpace = cut.lastIndexOf(' ');
        if (lastSpace > SUMMARY_MAX_LENGTH / 2) {
            cut = cut.substring(0, lastSpace);
        }
        return cut.stripTrailing().replaceAll("[,;:.\\-]+$", "") + "…";
    }
}
