package com.khmerculture.api.common;

import java.util.List;

/** One page of results, with the total number of matches across all pages. */
public record PageResponse<T>(List<T> items, long total, int limit, int offset) {
}
