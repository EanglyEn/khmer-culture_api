package com.khmerculture.api.item.repository;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.khmerculture.api.item.model.ItemField;
import com.khmerculture.api.item.model.ItemSearch;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * Reads and writes the {@code items} table. Each item is kept whole as JSON, exactly as the apps
 * read it, so its category-specific details and Khmer texts need no table of their own.
 */
@Repository
public class ItemRepository {

    private final NamedParameterJdbcTemplate jdbc;
    private final ObjectMapper objectMapper;

    public ItemRepository(NamedParameterJdbcTemplate jdbc, ObjectMapper objectMapper) {
        this.jdbc = jdbc;
        this.objectMapper = objectMapper;
    }

    public List<JsonNode> search(ItemSearch search) {
        StringBuilder where = new StringBuilder(" WHERE 1 = 1");
        MapSqlParameterSource params = new MapSqlParameterSource();
        if (search.query() != null) {
            // `data` holds every text of the item (descriptions, tags, place, Khmer texts).
            where.append(" AND (title LIKE :pattern ESCAPE '\\' OR khmer_title LIKE :pattern ESCAPE '\\'"
                    + " OR data LIKE :pattern ESCAPE '\\')");
            params.addValue("pattern", "%" + escapeLike(search.query()) + "%");
        }
        if (search.category() != null) {
            where.append(" AND category = :category");
            params.addValue("category", search.category().name());
        }
        if (search.featured() != null) {
            where.append(" AND featured = :featured");
            params.addValue("featured", search.featured() ? 1 : 0);
        }
        return jdbc.query("SELECT data FROM items" + where + " ORDER BY position", params, this::mapData);
    }

    /** Finds an item by id, ignoring case. */
    public Optional<JsonNode> findById(String id) {
        return jdbc.query("SELECT data FROM items WHERE id = :id", new MapSqlParameterSource("id", id), this::mapData)
                .stream()
                .findFirst();
    }

    /** Item count per category name; categories with no items are absent. */
    public Map<String, Long> countByCategory() {
        Map<String, Long> counts = new HashMap<>();
        jdbc.query("SELECT category, COUNT(*) AS n FROM items GROUP BY category",
                rs -> {
                    counts.put(rs.getString("category"), rs.getLong("n"));
                });
        return counts;
    }

    public long countAll() {
        Long count = jdbc.queryForObject("SELECT COUNT(*) FROM items", new MapSqlParameterSource(), Long.class);
        return count == null ? 0 : count;
    }

    /** Adds an item after the existing ones. The caller has checked that it has an id, title and category. */
    public void insert(JsonNode item) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("id", ItemField.ID.textOf(item))
                .addValue("category", ItemField.CATEGORY.textOf(item))
                .addValue("title", ItemField.TITLE.textOf(item))
                .addValue("khmerTitle", ItemField.KHMER_TITLE.textOf(item))
                .addValue("featured", ItemField.FEATURED.booleanOf(item) ? 1 : 0)
                .addValue("data", writeJson(item));
        jdbc.update("""
                INSERT INTO items (id, category, title, khmer_title, featured, position, data)
                VALUES (:id, :category, :title, :khmerTitle, :featured,
                        (SELECT COALESCE(MAX(position), 0) + 1 FROM items), :data)
                """, params);
    }

    private JsonNode mapData(ResultSet rs, int rowNum) throws SQLException {
        String json = rs.getString("data");
        try {
            return objectMapper.readTree(json);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Stored item is not valid JSON", e);
        }
    }

    private String writeJson(JsonNode item) {
        try {
            return objectMapper.writeValueAsString(item);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Could not convert item to JSON", e);
        }
    }

    /** Makes %, _ and \ in user text match literally inside LIKE. */
    private static String escapeLike(String value) {
        return value.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
