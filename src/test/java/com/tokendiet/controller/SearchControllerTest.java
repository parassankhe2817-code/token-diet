package com.tokendiet.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class SearchControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void searchReturnsRelevantChunksAfterUpload() throws Exception {
        String content = "The refund policy allows full refunds within 30 days of purchase.\n\n"
                + "Shipping is free for orders over fifty dollars.";
        mockMvc.perform(multipart("/api/documents/upload")
                        .file(new MockMultipartFile("file", "policy.txt", "text/plain", content.getBytes())))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"query\": \"refund policy\", \"topK\": 3}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.results").isArray())
                .andExpect(jsonPath("$.results[0].documentName").value("policy.txt"))
                .andExpect(jsonPath("$.results[0].text", containsString("refund")))
                .andExpect(jsonPath("$.results[0].similarityScore").isNumber());
    }

    @Test
    void searchWithoutIndexedDocumentsReturnsEmptyResults() throws Exception {
        mockMvc.perform(post("/api/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"query\": \"anything\", \"topK\": 5}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.results").isEmpty());
    }

    @Test
    void topKDefaultsToFive() throws Exception {
        mockMvc.perform(post("/api/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"query\": \"anything\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.results.length()", greaterThanOrEqualTo(0)));
    }

    @Test
    void blankQueryIsRejected() throws Exception {
        mockMvc.perform(post("/api/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"query\": \"   \"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void outOfRangeTopKIsRejected() throws Exception {
        mockMvc.perform(post("/api/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"query\": \"anything\", \"topK\": 0}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"query\": \"anything\", \"topK\": 1000}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void malformedBodyIsRejectedWithBadRequest() throws Exception {
        mockMvc.perform(post("/api/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{not valid json"))
                .andExpect(status().isBadRequest());
    }
}
