package com.khmerculture.api.item.repository;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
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
            where.append(" AND (title ILIKE :pattern ESCAPE '\\' OR khmer_title ILIKE :pattern ESCAPE '\\'"
                    + " OR data::text ILIKE :pattern ESCAPE '\\')");
            params.addValue("pattern", "%" + escapeLike(search.query()) + "%");
        }
        if (search.category() != null) {
            where.append(" AND category = :category");
            params.addValue("category", search.category().name());
        }
        if (search.featured() != null) {
            where.append(" AND featured = :featured");
            params.addValue("featured", search.featured());
        }
        return jdbc.query("SELECT data FROM items" + where + " ORDER BY position, id", params, this::mapData);
    }

    public Optional<JsonNode> findById(String id) {
        return jdbc.query("SELECT data FROM items WHERE id = LOWER(:id)", new MapSqlParameterSource("id", id), this::mapData)
                .stream()
                .findFirst();
    }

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

    public boolean exists(String id) {
        Long count = jdbc.queryForObject("SELECT COUNT(*) FROM items WHERE id = LOWER(:id)",
                new MapSqlParameterSource("id", id), Long.class);
        return count != null && count > 0;
    }

    public void update(JsonNode item) {
        jdbc.update("""
                UPDATE items
                SET category = :category, title = :title, khmer_title = :khmerTitle,
                    featured = :featured, data = CAST(:data AS JSON)
                WHERE id = LOWER(:id)
                """, fieldParams(item));
    }

    public boolean deleteById(String id) {
        return jdbc.update("DELETE FROM items WHERE id = LOWER(:id)", new MapSqlParameterSource("id", id)) > 0;
    }

    public void insert(JsonNode item) {
        jdbc.update("""
                INSERT INTO items (id, category, title, khmer_title, featured, position, data)
                VALUES (:id, :category, :title, :khmerTitle, :featured,
                        (SELECT COALESCE(MAX(position), 0) + 1 FROM items), CAST(:data AS JSON))
                """, fieldParams(item));
    }

    private MapSqlParameterSource fieldParams(JsonNode item) {
        return new MapSqlParameterSource()
                .addValue("id", ItemField.ID.textOf(item))
                .addValue("category", ItemField.CATEGORY.textOf(item))
                .addValue("title", ItemField.TITLE.textOf(item))
                .addValue("khmerTitle", ItemField.KHMER_TITLE.textOf(item))
                .addValue("featured", ItemField.FEATURED.booleanOf(item))
                .addValue("data", writeJson(item));
    }

    private JsonNode mapData(ResultSet rs, int rowNum) throws SQLException {
        String json = rs.getString("data");
        try {
            return objectMapper.readTree(json);
        } catch (JacksonException e) {
            throw new IllegalStateException("Stored item is not valid JSON", e);
        }
    }

    private String writeJson(JsonNode item) {
        try {
            return objectMapper.writeValueAsString(item);
        } catch (JacksonException e) {
            throw new IllegalStateException("Could not convert item to JSON", e);
        }
    }

    private static String escapeLike(String value) {
        return value.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
