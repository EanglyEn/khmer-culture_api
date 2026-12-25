package com.khmerculture.api.record.service;

import com.khmerculture.api.common.NotFoundException;
import com.khmerculture.api.common.PageResponse;
import com.khmerculture.api.record.dto.RecordRequest;
import com.khmerculture.api.record.model.Category;
import com.khmerculture.api.record.model.CultureRecord;
import com.khmerculture.api.record.model.ExploreItem;
import com.khmerculture.api.record.model.NameCount;
import com.khmerculture.api.record.model.RecordSearch;
import com.khmerculture.api.record.repository.RecordRepository;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class RecordService {

    private static final String RESOURCE = "Record";

    private final RecordRepository repository;

    public RecordService(RecordRepository repository) {
        this.repository = repository;
    }

    public PageResponse<CultureRecord> search(RecordSearch search) {
        return new PageResponse<>(
                repository.search(search),
                repository.count(search),
                search.limit(),
                search.offset());
    }

    public CultureRecord get(long id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException(RESOURCE, id));
    }

    public CultureRecord create(RecordRequest request) {
        return repository.insert(request.toRecordData());
    }

    public CultureRecord replace(long id, RecordRequest request) {
        return repository.update(id, request.toRecordData())
                .orElseThrow(() -> new NotFoundException(RESOURCE, id));
    }

    public void delete(long id) {
        if (!repository.deleteById(id)) {
            throw new NotFoundException(RESOURCE, id);
        }
    }

    public CultureRecord random(Category category) {
        return repository.findRandom(category).orElseThrow(() -> new NotFoundException(
                category == null ? "No records found" : "No records found in category '" + category + "'"));
    }

    public List<NameCount> categoryCounts() {
        Map<String, Long> counts = repository.countByCategory();
        return Arrays.stream(Category.values())
                .map(category -> new NameCount(category.value(), counts.getOrDefault(category.value(), 0L)))
                .toList();
    }

    public List<NameCount> provinceCounts() {
        return repository.countByProvince();
    }

    public List<NameCount> tagCounts() {
        return repository.countByTag();
    }

    public List<ExploreItem> exploreItems(RecordSearch search) {
        return repository.search(search).stream().map(ExploreItem::from).toList();
    }

    public long count() {
        return repository.countAll();
    }

    public boolean isEmpty() {
        return repository.countAll() == 0;
    }
}
