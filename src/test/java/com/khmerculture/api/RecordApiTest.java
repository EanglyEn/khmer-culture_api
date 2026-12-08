package com.khmerculture.api;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class RecordApiTest {

    @TempDir
    static Path tempDir;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () -> "jdbc:sqlite:" + tempDir.resolve("test.db"));
        registry.add("app.seed-sample-data", () -> "false");
    }

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    ObjectMapper objectMapper;

    @BeforeEach
    void clean() {
        jdbc.update("DELETE FROM records");
    }

    @Test
    void healthCheck() throws Exception {
        mvc.perform(get("/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ok"));
    }

    @Test
    void createGetReplaceDelete() throws Exception {
        long id = create("""
                {"title": "Khmer New Year", "category": "festival",
                 "description": "A traditional celebration marking the Khmer New Year.",
                 "province": "Phnom Penh", "tags": ["new year", "tradition"]}
                """);

        mvc.perform(get("/api/v1/records/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Khmer New Year"))
                .andExpect(jsonPath("$.category").value("festival"))
                .andExpect(jsonPath("$.tags", hasSize(2)))
                .andExpect(jsonPath("$.createdAt").exists());

        mvc.perform(put("/api/v1/records/" + id).contentType(MediaType.APPLICATION_JSON).content("""
                        {"title": "Choul Chnam Thmey", "category": "festival", "province": "Siem Reap"}
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Choul Chnam Thmey"))
                .andExpect(jsonPath("$.province").value("Siem Reap"))
                .andExpect(jsonPath("$.tags", hasSize(0)));

        mvc.perform(delete("/api/v1/records/" + id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/v1/records/" + id)).andExpect(status().isNotFound());
        mvc.perform(delete("/api/v1/records/" + id)).andExpect(status().isNotFound());
    }

    @Test
    void searchAndFilter() throws Exception {
        create("""
                {"title": "Khmer New Year", "category": "festival", "province": "Phnom Penh", "tags": ["tradition"]}""");
        create("""
                {"title": "Fish Amok", "category": "food", "description": "Steamed fish curry", "province": "Kampot"}""");
        create("""
                {"title": "Apsara Dance", "category": "dance", "province": "Siem Reap", "tags": ["royal"]}""");

        mvc.perform(get("/api/v1/records"))
                .andExpect(jsonPath("$.total").value(3))
                .andExpect(jsonPath("$.items", hasSize(3)));

        mvc.perform(get("/api/v1/records").param("q", "curry"))
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.items[0].title").value("Fish Amok"));

        mvc.perform(get("/api/v1/records").param("q", "royal"))
                .andExpect(jsonPath("$.items[0].title").value("Apsara Dance"));

        mvc.perform(get("/api/v1/records").param("category", "festival"))
                .andExpect(jsonPath("$.total").value(1));

        mvc.perform(get("/api/v1/records").param("province", "siem reap"))
                .andExpect(jsonPath("$.items[0].title").value("Apsara Dance"));

        mvc.perform(get("/api/v1/records").param("limit", "2").param("offset", "2"))
                .andExpect(jsonPath("$.total").value(3))
                .andExpect(jsonPath("$.items", hasSize(1)))
                .andExpect(jsonPath("$.limit").value(2))
                .andExpect(jsonPath("$.offset").value(2));

        mvc.perform(get("/api/v1/records").param("q", "%"))
                .andExpect(jsonPath("$.total").value(0));
    }

    @Test
    void rejectsInvalidInput() throws Exception {
        mvc.perform(post("/api/v1/records").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"category\": \"food\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details[0]", containsString("title")));

        mvc.perform(post("/api/v1/records").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\": \"X\", \"category\": \"sport\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details[0]", containsString("Unknown category")));

        mvc.perform(get("/api/v1/records").param("category", "sport"))
                .andExpect(status().isBadRequest());

        mvc.perform(get("/api/v1/records").param("limit", "500"))
                .andExpect(status().isBadRequest());

        mvc.perform(put("/api/v1/records/999").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\": \"X\", \"category\": \"other\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void corsAllowsConfiguredOrigins() throws Exception {
        mvc.perform(options("/api/v1/records")
                        .header("Origin", "http://localhost:5173")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"));

        mvc.perform(options("/api/v1/records")
                        .header("Origin", "http://evil.example")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isForbidden());
    }

    private long create(String json) throws Exception {
        String body = mvc.perform(post("/api/v1/records").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andReturn().getResponse().getContentAsString();
        JsonNode node = objectMapper.readTree(body);
        return node.get("id").asLong();
    }
}
