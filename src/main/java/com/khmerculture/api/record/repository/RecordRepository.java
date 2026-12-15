package com.khmerculture.api.record.repository;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.khmerculture.api.record.model.Category;
import com.khmerculture.api.record.model.CultureRecord;
import com.khmerculture.api.record.model.NameCount;
import com.khmerculture.api.record.model.RecordData;
import com.khmerculture.api.record.model.RecordSearch;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

/** Reads and writes records in the SQLite {@code records} table. Tags are stored as a JSON array. */
@Repository
public class RecordRepository {

    private static final TypeReference<List<String>> STRING_LIST = new TypeReference<>() { };

    private final NamedParameterJdbcTemplate jdbc;
    private final ObjectMapper objectMapper;

    public RecordRepository(NamedParameterJdbcTemplate jdbc, ObjectMapper objectMapper) {
        this.jdbc = jdbc;
        this.objectMapper = objectMapper;
    }

    public List<CultureRecord> search(RecordSearch search) {
        Filter filter = Filter.from(search);
        MapSqlParameterSource params = filter.params()
                .addValue("limit", search.limit())
                .addValue("offset", search.offset());
        return jdbc.query(
                "SELECT * FROM records" + filter.where() + " ORDER BY id LIMIT :limit OFFSET :offset",
                params, this::mapRow);
    }

    public long count(RecordSearch search) {
        Filter filter = Filter.from(search);
        return queryCount("SELECT COUNT(*) FROM records" + filter.where(), filter.params());
    }

    public long countAll() {
        return queryCount("SELECT COUNT(*) FROM records", new MapSqlParameterSource());
    }

    public Optional<CultureRecord> findById(long id) {
        return jdbc.query("SELECT * FROM records WHERE id = :id", new MapSqlParameterSource("id", id), this::mapRow)
                .stream()
                .findFirst();
    }

    public Optional<CultureRecord> findRandom(Category category) {
        MapSqlParameterSource params = new MapSqlParameterSource();
        String where = "";
        if (category != null) {
            where = " WHERE category = :category";
            params.addValue("category", category.value());
        }
        return jdbc.query("SELECT * FROM records" + where + " ORDER BY RANDOM() LIMIT 1", params, this::mapRow)
                .stream()
                .findFirst();
    }

    /** Record count per category value; categories with no records are absent. */
    public Map<String, Long> countByCategory() {
        Map<String, Long> counts = new HashMap<>();
        jdbc.query("SELECT category, COUNT(*) AS n FROM records GROUP BY category",
                rs -> {
                    counts.put(rs.getString("category"), rs.getLong("n"));
                });
        return counts;
    }

    /** Provinces ignoring case and blanks, most records first. */
    public List<NameCount> countByProvince() {
        return jdbc.query("""
                SELECT MIN(TRIM(province)) AS name, COUNT(*) AS n
                FROM records
                WHERE province IS NOT NULL AND TRIM(province) <> ''
                GROUP BY TRIM(province) COLLATE NOCASE
                ORDER BY n DESC, name
                """, this::mapNameCount);
    }

    /** Tags across all records (stored as JSON arrays), most records first. */
    public List<NameCount> countByTag() {
        return jdbc.query("""
                SELECT tag.value AS name, COUNT(DISTINCT records.id) AS n
                FROM records, json_each(records.tags) AS tag
                GROUP BY tag.value
                ORDER BY n DESC, name
                """, this::mapNameCount);
    }

    private NameCount mapNameCount(ResultSet rs, int rowNum) throws SQLException {
        return new NameCount(rs.getString("name"), rs.getLong("n"));
    }

    public CultureRecord insert(RecordData data) {
        String now = Instant.now().toString();
        MapSqlParameterSource params = fieldParams(data)
                .addValue("createdAt", now)
                .addValue("updatedAt", now);
        Long id = jdbc.queryForObject("""
                INSERT INTO records (title, category, description, province, tags, created_at, updated_at)
                VALUES (:title, :category, :description, :province, :tags, :createdAt, :updatedAt)
                RETURNING id
                """, params, Long.class);
        return findById(id).orElseThrow();
    }

    public Optional<CultureRecord> update(long id, RecordData data) {
        MapSqlParameterSource params = fieldParams(data)
                .addValue("updatedAt", Instant.now().toString())
                .addValue("id", id);
        int updated = jdbc.update("""
                UPDATE records
                SET title = :title, category = :category, description = :description,
                    province = :province, tags = :tags, updated_at = :updatedAt
                WHERE id = :id
                """, params);
        return updated == 0 ? Optional.empty() : findById(id);
    }

    public boolean deleteById(long id) {
        return jdbc.update("DELETE FROM records WHERE id = :id", new MapSqlParameterSource("id", id)) > 0;
    }

    private long queryCount(String sql, MapSqlParameterSource params) {
        Long count = jdbc.queryForObject(sql, params, Long.class);
        return count == null ? 0 : count;
    }

    private MapSqlParameterSource fieldParams(RecordData data) {
        return new MapSqlParameterSource()
                .addValue("title", data.title())
                .addValue("category", data.category().value())
                .addValue("description", data.description())
                .addValue("province", data.province())
                .addValue("tags", writeTags(data.tags()));
    }

    private CultureRecord mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new CultureRecord(
                rs.getLong("id"),
                rs.getString("title"),
                Category.fromValue(rs.getString("category")),
                rs.getString("description"),
                rs.getString("province"),
                readTags(rs.getString("tags")),
                Instant.parse(rs.getString("created_at")),
                Instant.parse(rs.getString("updated_at")));
    }

    private String writeTags(List<String> tags) {
        try {
            return objectMapper.writeValueAsString(tags);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Could not convert tags to JSON", e);
        }
    }

    private List<String> readTags(String json) {
        if (json == null || json.isBlank()) {
            return List.of();
        }
        try {
            return objectMapper.readValue(json, STRING_LIST);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Stored tags are not valid JSON: " + json, e);
        }
    }

    /** The WHERE clause and its parameters for a search, shared by the list and count queries. */
    private record Filter(String where, MapSqlParameterSource params) {

        static Filter from(RecordSearch search) {
            StringBuilder where = new StringBuilder(" WHERE 1 = 1");
            MapSqlParameterSource params = new MapSqlParameterSource();

            if (search.query() != null) {
                where.append(" AND (title LIKE :pattern ESCAPE '\\'"
                        + " OR description LIKE :pattern ESCAPE '\\'"
                        + " OR province LIKE :pattern ESCAPE '\\'"
                        + " OR tags LIKE :pattern ESCAPE '\\')");
                params.addValue("pattern", "%" + escapeLike(search.query()) + "%");
            }
            if (search.category() != null) {
                where.append(" AND category = :category");
                params.addValue("category", search.category().value());
            }
            if (search.province() != null) {
                where.append(" AND province = :province COLLATE NOCASE");
                params.addValue("province", search.province());
            }
            return new Filter(where.toString(), params);
        }

        /** Makes %, _ and \ in user text match literally inside LIKE. */
        private static String escapeLike(String value) {
            return value.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
        }
    }
}
