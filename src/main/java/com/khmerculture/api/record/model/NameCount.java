package com.khmerculture.api.record.model;

/** A name (category, province or tag) and how many records have it. */
public record NameCount(String name, long count) {
}
