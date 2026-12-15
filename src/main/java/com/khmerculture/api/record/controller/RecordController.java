package com.khmerculture.api.record.controller;

import com.khmerculture.api.common.PageResponse;
import com.khmerculture.api.record.dto.RecordRequest;
import com.khmerculture.api.record.model.Category;
import com.khmerculture.api.record.model.CultureRecord;
import com.khmerculture.api.record.model.RecordSearch;
import com.khmerculture.api.record.service.RecordService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/v1/records")
public class RecordController {

    private final RecordService recordService;

    public RecordController(RecordService recordService) {
        this.recordService = recordService;
    }

    @GetMapping
    public PageResponse<CultureRecord> search(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Category category,
            @RequestParam(required = false) String province,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int limit,
            @RequestParam(defaultValue = "0") @Min(0) int offset) {
        return recordService.search(new RecordSearch(q, category, province, limit, offset));
    }

    /** One record picked at random, optionally from a single category. */
    @GetMapping("/random")
    public CultureRecord random(@RequestParam(required = false) Category category) {
        return recordService.random(category);
    }

    @GetMapping("/{id}")
    public CultureRecord get(@PathVariable long id) {
        return recordService.get(id);
    }

    @PostMapping
    public ResponseEntity<CultureRecord> create(@Valid @RequestBody RecordRequest request) {
        CultureRecord created = recordService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public CultureRecord replace(@PathVariable long id, @Valid @RequestBody RecordRequest request) {
        return recordService.replace(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable long id) {
        recordService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
