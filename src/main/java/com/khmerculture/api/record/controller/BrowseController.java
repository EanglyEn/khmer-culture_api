package com.khmerculture.api.record.controller;

import com.khmerculture.api.record.model.NameCount;
import com.khmerculture.api.record.service.RecordService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Lists the values records can be browsed by, each with its record count. */
@RestController
@RequestMapping("/api/v1")
public class BrowseController {

    private final RecordService recordService;

    public BrowseController(RecordService recordService) {
        this.recordService = recordService;
    }

    /** Every category, including those with no records yet. */
    @GetMapping("/categories")
    public List<NameCount> categories() {
        return recordService.categoryCounts();
    }

    /** Provinces used by at least one record, most records first. */
    @GetMapping("/provinces")
    public List<NameCount> provinces() {
        return recordService.provinceCounts();
    }

    /** Tags used by at least one record, most records first. */
    @GetMapping("/tags")
    public List<NameCount> tags() {
        return recordService.tagCounts();
    }
}
