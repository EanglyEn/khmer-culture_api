package com.khmerculture.api.record;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class RecordRepository {

    private static final TypeReference<List<String>> STRING_LIST = new TypeReference<>() { };

    private final JdbcTemplate jdbc;
    private final ObjectMapper objectMapper;
    private final RowMapper<CultureRecord> rowMapper = this::mapRow;

    public RecordRepository(JdbcTemplate jdbc, ObjectMapper objectMapper) {
        this.jdbc = jdbc;
        this.objectMapper = objectMapper;
    }

    public RecordPage search(String q, Category category, String province, int limit, int offset) {
        StringBuilder where = new StringBuilder(" WHERE 1 = 1");
        List<Object> params = new ArrayList<>();

        if (q != null && !q.isBlank()) {
            String pattern = "%" + escapeLike(q.trim()) + "%";
            where.append(" AND (title LIKE ? ESCAPE '\\' OR description LIKE ? ESCAPE '\\'"
                    + " OR tags LIKE ? ESCAPE '\\' OR province LIKE ? ESCAPE '\\')");
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
        }
        if (category != null) {
            where.append(" AND category = ?");
            params.add(category.value());
        }
        if (province != null && !province.isBlank()) {
            where.append(" AND province = ? COLLATE NOCASE");
            params.add(province.trim());
        }

        Long total = jdbc.queryForObject("SELECT COUNT(*) FROM records" + where, Long.class, params.toArray());

        List<Object> pageParams = new ArrayList<>(params);
        pageParams.add(limit);
        pageParams.add(offset);
        List<CultureRecord> items = jdbc.query(
                "SELECT * FROM records" + where + " ORDER BY id LIMIT ? OFFSET ?",
                rowMapper, pageParams.toArray());

        return new RecordPage(items, total == null ? 0 : total, limit, offset);
    }

    public long count() {
        Long total = jdbc.queryForObject("SELECT COUNT(*) FROM records", Long.class);
        return total == null ? 0 : total;
    }

    public Optional<CultureRecord> findById(long id) {
        return jdbc.query("SELECT * FROM records WHERE id = ?", rowMapper, id).stream().findFirst();
    }

    public CultureRecord insert(RecordRequest request) {
        String now = Instant.now().toString();
        Long id = jdbc.queryForObject(
                "INSERT INTO records (title, category, description, province, tags, created_at, updated_at)"
                        + " VALUES (?, ?, ?, ?, ?, ?, ?) RETURNING id",
                Long.class,
                request.title().trim(), request.category().value(), request.description(),
                trimToNull(request.province()), toJson(request.tagsOrEmpty()), now, now);
        return findById(id).orElseThrow();
    }

    public Optional<CultureRecord> replace(long id, RecordRequest request) {
        int updated = jdbc.update(
                "UPDATE records SET title = ?, category = ?, description = ?, province = ?, tags = ?,"
                        + " updated_at = ? WHERE id = ?",
                request.title().trim(), request.category().value(), request.description(),
                trimToNull(request.province()), toJson(request.tagsOrEmpty()), Instant.now().toString(), id);
        return updated == 0 ? Optional.empty() : findById(id);
    }

    public boolean delete(long id) {
        return jdbc.update("DELETE FROM records WHERE id = ?", id) > 0;
    }

    private CultureRecord mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new CultureRecord(
                rs.getLong("id"),
                rs.getString("title"),
                Category.fromValue(rs.getString("category")),
                rs.getString("description"),
                rs.getString("province"),
                fromJson(rs.getString("tags")),
                Instant.parse(rs.getString("created_at")),
                Instant.parse(rs.getString("updated_at")));
    }

    private String toJson(List<String> tags) {
        try {
            return objectMapper.writeValueAsString(tags);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Could not serialize tags", e);
        }
    }

    private List<String> fromJson(String json) {
        if (json == null || json.isBlank()) {
            return List.of();
        }
        try {
            return objectMapper.readValue(json, STRING_LIST);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Stored tags are not valid JSON", e);
        }
    }

    private static String escapeLike(String value) {
        return value.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }

    private static String trimToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
