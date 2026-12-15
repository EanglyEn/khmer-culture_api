package com.khmerculture.api.record.controller;

import static org.hamcrest.Matchers.anyOf;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.khmerculture.api.support.IntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

class BrowseControllerTest extends IntegrationTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcTemplate jdbc;

    @BeforeEach
    void addRecords() throws Exception {
        jdbc.update("DELETE FROM records");
        create("""
                {"title": "Khmer New Year", "category": "festival", "province": "Phnom Penh", "tags": ["tradition", "new year"]}""");
        create("""
                {"title": "Water Festival", "category": "festival", "province": "phnom penh", "tags": ["tradition"]}""");
        create("""
                {"title": "Fish Amok", "category": "food", "province": "Kampot"}""");
    }

    @Test
    void categoriesListsEveryCategoryWithCounts() throws Exception {
        mvc.perform(get("/api/v1/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(8)))
                .andExpect(jsonPath("$[?(@.name == 'festival')].count").value(2))
                .andExpect(jsonPath("$[?(@.name == 'food')].count").value(1))
                .andExpect(jsonPath("$[?(@.name == 'dance')].count").value(0));
    }

    @Test
    void provincesGroupIgnoringCaseMostFirst() throws Exception {
        mvc.perform(get("/api/v1/provinces"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].name", anyOf(is("Phnom Penh"), is("phnom penh"))))
                .andExpect(jsonPath("$[0].count").value(2))
                .andExpect(jsonPath("$[1].name").value("Kampot"));
    }

    @Test
    void tagsCountRecordsMostFirst() throws Exception {
        mvc.perform(get("/api/v1/tags"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].name").value("tradition"))
                .andExpect(jsonPath("$[0].count").value(2))
                .andExpect(jsonPath("$[1].name").value("new year"));
    }

    @Test
    void randomReturnsARecordFromTheCategory() throws Exception {
        mvc.perform(get("/api/v1/records/random").param("category", "food"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Fish Amok"));
        mvc.perform(get("/api/v1/records/random"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists());
    }

    @Test
    void randomReturns404WhenNothingMatches() throws Exception {
        mvc.perform(get("/api/v1/records/random").param("category", "dance"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error", containsString("dance")));
    }

    private void create(String json) throws Exception {
        mvc.perform(post("/api/v1/records").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated());
    }
}
