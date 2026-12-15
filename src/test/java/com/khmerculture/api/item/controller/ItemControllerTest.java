package com.khmerculture.api.item.controller;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.khmerculture.api.item.service.ItemService;
import com.khmerculture.api.support.IntegrationTest;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

class ItemControllerTest extends IntegrationTest {

    private static final String ITEMS = "/api/v1/items";

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    ObjectMapper objectMapper;

    @Autowired
    ItemService itemService;

    @BeforeEach
    void addItems() throws Exception {
        jdbc.update("DELETE FROM items");
        itemService.addAll(List.of(
                item("""
                        {"id": "angkor_wat", "title": "Angkor Wat", "khmerTitle": "ប្រាសាទអង្គរវត្ត",
                         "category": "ARCHITECTURE", "isFeatured": true, "tags": ["UNESCO", "Temple"],
                         "location": {"name": "Angkor Archaeological Park", "province": "Siem Reap",
                                      "latitude": 13.4125, "longitude": 103.867},
                         "details": {"type": "Architecture", "builtBy": "King Suryavarman II"}}"""),
                item("""
                        {"id": "fish_amok", "title": "Fish Amok", "khmerTitle": "អាម៉ុកត្រី",
                         "category": "CUISINE", "isFeatured": false,
                         "details": {"type": "Cuisine", "keyIngredients": ["fish", "kroeung"]}}"""),
                item("""
                        {"id": "lok_lak", "title": "Beef Lok Lak", "category": "CUISINE",
                         "details": {"type": "Cuisine"}}""")));
    }

    @Test
    void listsItemsInOrderInTheAppsShape() throws Exception {
        mvc.perform(get(ITEMS))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0].id").value("angkor_wat"))
                .andExpect(jsonPath("$[0].khmerTitle").value("ប្រាសាទអង្គរវត្ត"))
                .andExpect(jsonPath("$[0].location.latitude").value(13.4125))
                .andExpect(jsonPath("$[0].details.type").value("Architecture"))
                .andExpect(jsonPath("$[2].id").value("lok_lak"));
    }

    @Test
    void filtersByCategoryIgnoringCase() throws Exception {
        mvc.perform(get(ITEMS).param("category", "cuisine"))
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id").value("fish_amok"));
    }

    @Test
    void filtersFeatured() throws Exception {
        mvc.perform(get(ITEMS).param("featured", "true"))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value("angkor_wat"));
    }

    @Test
    void searchesKhmerTitleTagsDetailsAndPlace() throws Exception {
        mvc.perform(get(ITEMS).param("q", "អាម៉ុក")).andExpect(jsonPath("$[0].id").value("fish_amok"));
        mvc.perform(get(ITEMS).param("q", "unesco")).andExpect(jsonPath("$[0].id").value("angkor_wat"));
        mvc.perform(get(ITEMS).param("q", "kroeung")).andExpect(jsonPath("$[0].id").value("fish_amok"));
        mvc.perform(get(ITEMS).param("q", "siem reap")).andExpect(jsonPath("$", hasSize(1)));
        mvc.perform(get(ITEMS).param("q", "%")).andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void getsOneItemIgnoringCase() throws Exception {
        mvc.perform(get(ITEMS + "/Fish_Amok"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Fish Amok"))
                .andExpect(jsonPath("$.details.keyIngredients", hasSize(2)));
    }

    @Test
    void missingItemReturns404() throws Exception {
        mvc.perform(get(ITEMS + "/nope"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Item nope not found"));
    }

    @Test
    void categoriesListsAllTenWithNamesAndCounts() throws Exception {
        mvc.perform(get(ITEMS + "/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(10)))
                .andExpect(jsonPath("$[0].key").value("ARCHITECTURE"))
                .andExpect(jsonPath("$[0].displayName").value("Architectural Wonders"))
                .andExpect(jsonPath("$[0].khmerName").value("ប្រាសាទ និងស្ថាបត្យកម្ម"))
                .andExpect(jsonPath("$[0].count").value(1))
                .andExpect(jsonPath("$[?(@.key == 'CUISINE')].count").value(2))
                .andExpect(jsonPath("$[?(@.key == 'DANCE')].count").value(0));
    }

    @Test
    void rejectsUnknownCategory() throws Exception {
        mvc.perform(get(ITEMS).param("category", "sport"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details[0]", containsString("Allowed: ARCHITECTURE")));
    }

    private JsonNode item(String json) throws Exception {
        return objectMapper.readTree(json);
    }
}
