package com.khmerculture.api.admin;

import com.khmerculture.api.item.model.CategorySummary;
import com.khmerculture.api.record.model.NameCount;
import java.util.List;

public record AdminSummary(
        long items,
        long records,
        List<CategorySummary> itemCategories,
        List<NameCount> recordCategories) {
}
