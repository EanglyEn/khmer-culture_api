package com.khmerculture.api.record;

import java.util.List;

public record RecordPage(List<CultureRecord> items, long total, int limit, int offset) {
}
