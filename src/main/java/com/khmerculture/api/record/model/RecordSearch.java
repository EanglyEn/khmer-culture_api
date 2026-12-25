package com.khmerculture.api.record.model;

public record RecordSearch(String query, Category category, String province, int limit, int offset) {

    public RecordSearch {
        query = blankToNull(query);
        province = blankToNull(province);
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
