package com.khmerculture.api.record.controller;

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

import com.fasterxml.jackson.databind.ObjectMapper;
import com.khmerculture.api.support.IntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

class RecordControllerTest extends IntegrationTest {

    private static final String RECORDS = "/api/v1/records";

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    ObjectMapper objectMapper;

    @BeforeEach
    void emptyDatabase() {
        jdbc.update("DELETE FROM records");
    }

    @Nested
    class Crud {

        @Test
        void createGetReplaceDelete() throws Exception {
            long id = create("""
                    {"title": "  Khmer New Year ", "category": "festival",
                     "description": "A traditional celebration marking the Khmer New Year.",
                     "province": "Phnom Penh", "tags": ["new year", "tradition", "tradition"]}
                    """);

            mvc.perform(get(RECORDS + "/" + id))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.title").value("Khmer New Year"))
                    .andExpect(jsonPath("$.category").value("festival"))
                    .andExpect(jsonPath("$.tags", hasSize(2)))
                    .andExpect(jsonPath("$.createdAt").exists());

            putJson(RECORDS + "/" + id, """
                    {"title": "Choul Chnam Thmey", "category": "festival", "province": "Siem Reap"}
                    """)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.title").value("Choul Chnam Thmey"))
                    .andExpect(jsonPath("$.province").value("Siem Reap"))
                    .andExpect(jsonPath("$.tags", hasSize(0)));

            mvc.perform(delete(RECORDS + "/" + id)).andExpect(status().isNoContent());
            mvc.perform(get(RECORDS + "/" + id)).andExpect(status().isNotFound());
        }

        @Test
        void missingRecordReturns404() throws Exception {
            mvc.perform(get(RECORDS + "/999"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.error").value("Record 999 not found"));
            putJson(RECORDS + "/999", "{\"title\": \"X\", \"category\": \"other\"}")
                    .andExpect(status().isNotFound());
            mvc.perform(delete(RECORDS + "/999")).andExpect(status().isNotFound());
        }
    }

    @Nested
    class Search {

        @BeforeEach
        void addRecords() throws Exception {
            create("""
                    {"title": "Khmer New Year", "category": "festival", "province": "Phnom Penh", "tags": ["tradition"]}""");
            create("""
                    {"title": "Fish Amok", "category": "food", "description": "Steamed fish curry", "province": "Kampot"}""");
            create("""
                    {"title": "Apsara Dance", "category": "dance", "province": "Siem Reap", "tags": ["royal"]}""");
        }

        @Test
        void listsAll() throws Exception {
            mvc.perform(get(RECORDS))
                    .andExpect(jsonPath("$.total").value(3))
                    .andExpect(jsonPath("$.items", hasSize(3)));
        }

        @Test
        void matchesTextInDescriptionAndTags() throws Exception {
            mvc.perform(get(RECORDS).param("q", "curry"))
                    .andExpect(jsonPath("$.total").value(1))
                    .andExpect(jsonPath("$.items[0].title").value("Fish Amok"));
            mvc.perform(get(RECORDS).param("q", "royal"))
                    .andExpect(jsonPath("$.items[0].title").value("Apsara Dance"));
        }

        @Test
        void treatsLikeWildcardsAsPlainText() throws Exception {
            mvc.perform(get(RECORDS).param("q", "%"))
                    .andExpect(jsonPath("$.total").value(0));
        }

        @Test
        void filtersByCategoryAndProvince() throws Exception {
            mvc.perform(get(RECORDS).param("category", "festival"))
                    .andExpect(jsonPath("$.total").value(1));
            mvc.perform(get(RECORDS).param("province", "siem reap"))
                    .andExpect(jsonPath("$.items[0].title").value("Apsara Dance"));
        }

        @Test
        void pages() throws Exception {
            mvc.perform(get(RECORDS).param("limit", "2").param("offset", "2"))
                    .andExpect(jsonPath("$.total").value(3))
                    .andExpect(jsonPath("$.items", hasSize(1)))
                    .andExpect(jsonPath("$.limit").value(2))
                    .andExpect(jsonPath("$.offset").value(2));
        }
    }

    @Nested
    class Validation {

        @Test
        void requiresTitle() throws Exception {
            postJson("{\"category\": \"food\"}")
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error").value("Validation failed"))
                    .andExpect(jsonPath("$.details[0]", containsString("title")));
        }

        @Test
        void rejectsUnknownCategoryInBody() throws Exception {
            postJson("{\"title\": \"X\", \"category\": \"sport\"}")
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.details[0]", containsString("Unknown category")));
        }

        @Test
        void rejectsMalformedJson() throws Exception {
            postJson("{not json")
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.details[0]").value("Malformed JSON body"));
        }

        @Test
        void rejectsBadQueryParameters() throws Exception {
            mvc.perform(get(RECORDS).param("category", "sport"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.details[0]", containsString("Allowed: festival")));
            mvc.perform(get(RECORDS).param("limit", "500"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.details[0]", containsString("limit")));
            mvc.perform(get(RECORDS + "/abc"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.details[0]").value("id: invalid value 'abc'"));
        }
    }

    @Nested
    class Cors {

        @Test
        void allowsConfiguredOrigin() throws Exception {
            preflightFrom("http://localhost:5173")
                    .andExpect(status().isOk())
                    .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"));
        }

        @Test
        void rejectsOtherOrigins() throws Exception {
            preflightFrom("http://evil.example").andExpect(status().isForbidden());
        }

        private ResultActions preflightFrom(String origin) throws Exception {
            return mvc.perform(options(RECORDS)
                    .header("Origin", origin)
                    .header("Access-Control-Request-Method", "POST"));
        }
    }

    private long create(String json) throws Exception {
        String body = postJson(json)
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(body).get("id").asLong();
    }

    private ResultActions postJson(String json) throws Exception {
        return mvc.perform(post(RECORDS).contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private ResultActions putJson(String url, String json) throws Exception {
        return mvc.perform(put(url).contentType(MediaType.APPLICATION_JSON).content(json));
    }
}
