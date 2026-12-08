package com.khmerculture.api.record.model;

/**
 * Filters and paging for listing records. Blank text filters are treated as absent.
 *
 * @param query    text to find in the title, description, province, or tags
 * @param category only records in this category
 * @param province only records in this province, ignoring case
 */
public record RecordSearch(String query, Category category, String province, int limit, int offset) {

    public RecordSearch {
        query = blankToNull(query);
        province = blankToNull(province);
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
