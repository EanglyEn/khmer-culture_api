package com.khmerculture.api.record.controller;

import com.khmerculture.api.record.model.Category;
import com.khmerculture.api.record.model.ExploreItem;
import com.khmerculture.api.record.model.NameCount;
import com.khmerculture.api.record.model.RecordSearch;
import com.khmerculture.api.record.service.RecordService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class BrowseController {

    private final RecordService recordService;

    public BrowseController(RecordService recordService) {
        this.recordService = recordService;
    }

    @GetMapping("/categories")
    public List<NameCount> categories() {
        return recordService.categoryCounts();
    }

    @GetMapping("/provinces")
    public List<NameCount> provinces() {
        return recordService.provinceCounts();
    }

    @GetMapping("/tags")
    public List<NameCount> tags() {
        return recordService.tagCounts();
    }

    @GetMapping("/explore/items")
    public List<ExploreItem> exploreItems(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Category category,
            @RequestParam(required = false) String province,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int limit,
            @RequestParam(defaultValue = "0") @Min(0) int offset) {
        return recordService.exploreItems(new RecordSearch(q, category, province, limit, offset));
    }
}
